package com.branch.config;


import com.branch.service.route.tools.ContextTool;
import com.branch.service.route.tools.IDTool;
import com.branch.service.route.tools.ComprehensiveTool;
import com.branch.service.route.tools.PriceTool;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.api.Advisor;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AgentConfig {

    @Bean("routeChatClient")
    public ChatClient routeChatClient(OpenAiChatModel model, @Qualifier("loggerAdvisor") Advisor loggerAdvisor) {
        return ChatClient.builder(model)
                .defaultAdvisors(loggerAdvisor)
                .build();
    }

    @Bean("ID")
    public ChatClient toolClient1(OpenAiChatModel model,
                                  @Qualifier(value = "loggerAdvisor") Advisor loggerAdvisor,
                                  @Qualifier(value = "messageWindowAdvisor") Advisor messageWindowAdvisor,
                                  IDTool idTool) {
        return ChatClient.builder(model)
                .defaultAdvisors(loggerAdvisor, messageWindowAdvisor) //添加 Advisor 功能增强
                .defaultTools(idTool)
                .build();
    }
    @Bean("PRICE")
    public ChatClient toolClient2(OpenAiChatModel model,
                                  @Qualifier("loggerAdvisor") Advisor loggerAdvisor,
                                  @Qualifier("messageWindowAdvisor") Advisor messageWindowAdvisor,
                                  PriceTool priceTool) {
        return ChatClient.builder(model)
                .defaultAdvisors(loggerAdvisor, messageWindowAdvisor) //添加 Advisor 功能增强
                .defaultTools(priceTool)
                .build();
    }
    @Bean("CONTEXT")
    public ChatClient toolClient3(OpenAiChatModel model,
                                  @Qualifier("loggerAdvisor") Advisor loggerAdvisor,
                                  @Qualifier("messageWindowAdvisor") Advisor messageWindowAdvisor,
                                  ContextTool contextTool) {
        return ChatClient.builder(model)
                .defaultAdvisors(loggerAdvisor, messageWindowAdvisor) //添加 Advisor 功能增强
                .defaultTools(contextTool)
                .build();
    }
    @Bean("COMPREHENSIVE")
    public ChatClient toolClient4(OpenAiChatModel model,
                                  @Qualifier("loggerAdvisor") Advisor loggerAdvisor,
                                  @Qualifier("messageWindowAdvisor") Advisor messageWindowAdvisor,
                                  ComprehensiveTool comprehensiveTool) {
        return ChatClient.builder(model)
                .defaultAdvisors(loggerAdvisor, messageWindowAdvisor) //添加 Advisor 功能增强
                .defaultTools(comprehensiveTool)
                .build();
    }

}

