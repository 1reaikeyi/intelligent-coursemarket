package com.branch.service.route;

import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;

import com.branch.config.SystemPromptConfig;
import com.branch.enums.ChatEventTypeEnum;
import com.branch.model.vo.ChatEventVO;
import com.branch.service.route.tools.ToolResultHolder;
import com.branch.service.route.tools.ToolService;
import com.branch.service.session.SessionService;
import jakarta.annotation.Resource;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;


import java.time.LocalDateTime;
import java.util.Map;

@Service
public class IDToolServiceImpl implements ToolService {
    @Resource(name = "ID")
    private ChatClient toolClient;
    @Autowired
    private SystemPromptConfig systemPromptConfig;
    @Autowired
    private StringRedisTemplate stringRedisTemplate;
    @Autowired
    private ChatMemory chatMemory;
    @Autowired
    private SessionService sessionService;

    private final static String OUTPUT_STATUS = "OUTPUT_STATUS";

    private static final String REQUEST_ID = "requestId";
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
        //会话id-->转sessionId
        var conversationId = ToolService.getConversationId(sessionId);
        // 生成请求id
        var requestId = IdUtil.fastSimpleUUID();
        //控制是否stop
        var outputHash = stringRedisTemplate.boundHashOps(OUTPUT_STATUS);
        return toolClient.prompt()
                .user(question)
                .advisors(advisorSpec -> advisorSpec
                        .param(ChatMemory.CONVERSATION_ID, conversationId))
                .system(promptSystemSpec -> promptSystemSpec
                        .text(systemPromptConfig.getIdAgentSystemMessage().get())
                        .param("now", LocalDateTime.now())
                )
                //通过工具上下文传递参数
                .toolContext(Map.of(REQUEST_ID, requestId))

                .stream()
                .chatResponse()
                .doFirst(() -> outputHash.put(sessionId, "true"))
                .doFinally(signalType -> outputHash.delete(sessionId))
                //stop时仍然输出，当输出被取消时，保存输出的内容到历史记录中
                .doOnCancel(() -> {
                    this.saveStopHistoryRecord(conversationId, outputBuilder.toString());
                })
                //控制是否继续
                .takeWhile(chatResponse -> outputHash.get(sessionId) != null )

                // 流式返回的部分分块getResult() 可能为 null，直接跳过
                .filter(chatResponse -> chatResponse != null)
                .map(chatResponse -> {
                    var finishReason = chatResponse.getResult().getMetadata().getFinishReason();
                    if (StrUtil.equals("STOP", finishReason)) {
                        var messageId = chatResponse.getMetadata().getId();
                        ToolResultHolder.put(messageId, REQUEST_ID, requestId);
                    }
                    String response = chatResponse.getResult().getOutput().getText();
                    outputBuilder.append(response);
                    ChatEventVO chatEventVO = ChatEventVO.builder()
                            .eventData(response)
                            .eventType(ChatEventTypeEnum.DATA.getValue())
                            .build();
                    return chatEventVO;
                })

                .concatWith(Flux.defer(() -> {
                    // 通过请求id获取到参数列表，如果不为空，就将其追加到返回结果中
                    var map = ToolResultHolder.get(requestId);
                    if (ObjectUtil.isEmpty(map)) {
                        return Flux.just(new ChatEventVO("STOP",ChatEventTypeEnum.STOP.getValue()));
                    }
                    ToolResultHolder.remove(requestId); // 清除参数列表
                    // 响应给前端的参数数据
                    return Flux.just(new ChatEventVO(map,ChatEventTypeEnum.DATA.getValue()),
                            new ChatEventVO("STOP",ChatEventTypeEnum.STOP.getValue()));
                }));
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
