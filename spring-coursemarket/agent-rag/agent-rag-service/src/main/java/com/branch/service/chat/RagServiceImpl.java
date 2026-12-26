package com.branch.service.chat;

import com.branch.config.SystemPromptConfig;
import lombok.extern.slf4j.Slf4j;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import com.branch.enums.ChatEventTypeEnum;
import com.branch.model.vo.ChatEventVO;

import com.branch.service.session.SessionService;
import reactor.core.publisher.Flux;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
public class RagServiceImpl implements RagService {
    @Autowired
    private ChatClient ragClient;
    @Autowired
    private SystemPromptConfig systemPromptConfig;
    @Autowired
    private StringRedisTemplate stringRedisTemplate;
    @Autowired
    private ChatMemory chatMemory;
    @Autowired
    private SessionService sessionService;
    @Autowired
    private VectorStore vectorStore;

    private final static String  OUTPUT_STATUS = "OUTPUT_STATUS";
    /**
     * chat
     *
     * @param question  问题
     * @param sessionId 会话id
     * @return 回答内容
     */
    @Override
    public Flux<ChatEventVO> chat(String question, String sessionId) {
        sessionService.updateTitle(sessionId,question);
        // (1)大模型输出内容的缓存器，用于在输出中断后的数据存储
        var outputBuilder = new StringBuilder();
        var conversationId = RagService.getConversationId(sessionId);
        var outputHash = stringRedisTemplate.boundHashOps(OUTPUT_STATUS);
        // 创建RAG
        String result = rag(question,sessionId);
        if (result == null){
            return Flux.just(
                    ChatEventVO.builder()
                            .eventData("抱歉，知识库中未找到相关信息，无法回答。")
                            .eventType(ChatEventTypeEnum.DATA.getValue())
                            .build(),
                    ChatEventVO.builder()
                            .eventType(ChatEventTypeEnum.STOP.getValue())
                            .build());
        }
//        if (result != null){}
        return ragClient.prompt()
                .user(result)
                //局部参数
                .advisors(advisorSpec -> advisorSpec
                        //会话记忆
                        .param(ChatMemory.CONVERSATION_ID, conversationId))
                //系统role
                .system(promptSystemSpec -> promptSystemSpec
                        .text(systemPromptConfig.getChatSystemMessage().get())
                        .param("now", LocalDateTime.now())
                )
                .stream()
                .chatResponse()
                // 第一次输出内容时执行
                .doFirst(() -> outputHash.put(sessionId, "true"))  // 将布尔值转换为字符串存入 Redis
                .doFinally(signalType -> outputHash.delete(sessionId))
                // 控制是否继续：停止标记被删除时，先保存已输出内容，再终止流
                .takeWhile(chatResponse -> {
                    if (outputHash.get(sessionId) == null) {
                        this.saveStopHistoryRecord(conversationId, outputBuilder.toString());
                        return false;
                    }
                    return true;
                })
                // 流式返回的部分分块getResult() 可能为 null，直接跳过
                .filter(chatResponse -> chatResponse != null
                        && chatResponse.getResult() != null
                        && chatResponse.getResult().getOutput() != null
                        && chatResponse.getResult().getOutput().getText() != null)
                .map(chatResponse -> {
                    String response = chatResponse.getResult().getOutput().getText();
                    // 追加到输出内容中
                    outputBuilder.append(response);
                    ChatEventVO chatEventVO = ChatEventVO.builder()
                            .eventData(response)
                            .eventType(ChatEventTypeEnum.DATA.getValue())
                            .build();
                    return chatEventVO;
                })
                //异常处理
                .onErrorResume(e -> {
                    log.error("对话流式输出异常, sessionId={}", sessionId, e);
                    outputHash.delete(sessionId);
                    return Flux.just(ChatEventVO.builder()
                            .eventData("生成失败，请稍后重试")
                            .eventType(ChatEventTypeEnum.DATA.getValue())
                            .build());
                })
                //添加结束标志
                .concatWith(Flux.just(ChatEventVO.builder()
                        .eventType(ChatEventTypeEnum.STOP.getValue())
                        .build()));
    }
    /**
     * 保存停止输出的记录
     *
     * @param conversationId 会话id
     * @param content        大模型输出的内容
     */
    private void saveStopHistoryRecord(String conversationId, String content) {
        chatMemory.add(conversationId, new AssistantMessage(content));
    }

    private String rag(String question, String sessionId) {
        SearchRequest searchRequest = SearchRequest.builder()
                .query(question)
                .similarityThreshold(0.6d)
                .topK(2)
                .build();
        List<Document> retrievedDocs = vectorStore.similaritySearch(searchRequest);

        if (retrievedDocs.isEmpty()) {
            log.warn("RAG未命中, question={}, sessionId={}, 召回数={}, 最高分={}",
                    question, sessionId, retrievedDocs.size(),
                    retrievedDocs.stream()
                            .map(Document::getScore)
                            .filter(java.util.Objects::nonNull)
                            .max(Double::compareTo)
                            .map(String::valueOf)
                            .orElse("无召回"));
            return null;
        }

        log.info("RAG命中, question={}, 召回数={}, 达标数={}, top1分数={}",
                question, retrievedDocs.size(), retrievedDocs.size(),
                retrievedDocs.get(0).getScore());

        String context = retrievedDocs.stream()
                .map(Document::getText)
                .collect(Collectors.joining("\n---\n"));
        String prompt = """
                         请根据以下参考上下文回答问题。如果上下文中没有答案，请明确说"不知道"。
                         ## 参考上下文
                         %s
                         ## 问题
                         %s
                        """ .formatted(context, question);
        return prompt;
    }
    /**
     * 停止生成
     *
     * @param sessionId 会话id
     */
    @Override
    public void stop(String sessionId) {
        var outputHash = stringRedisTemplate.boundHashOps(OUTPUT_STATUS);
        // 移除标记
        outputHash.delete(sessionId);
    }
}
