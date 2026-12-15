package graph.service.route;

import cn.hutool.core.util.StrUtil;
import graph.config.SystemPromptConfig;
import lombok.extern.slf4j.Slf4j;
import jakarta.annotation.Resource;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


/**
 * 路由智能体：只负责识别意图，返回智能体标识符或固定回复，不执行业务查询
 */
@Slf4j
@Service
public class RouteAgent {

    @Resource(name = "routeChatClient")
    private ChatClient routeChatClient;

    @Autowired
    private SystemPromptConfig systemPromptConfig;

    public String route(String question) {
        String routeResult = routeChatClient.prompt()
                .user(question)
                .system(promptSystemSpec -> promptSystemSpec
                        .text(systemPromptConfig.getRouteAgentSystemMessage().get()))
                .call()
                .content();
        log.info("路由结果: {}，问题: {}", routeResult, question);
        return routeResult;
    }
}
