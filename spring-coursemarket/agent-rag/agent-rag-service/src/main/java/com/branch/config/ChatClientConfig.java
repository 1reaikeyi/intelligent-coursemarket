package com.branch.config;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.api.Advisor;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ChatClientConfig {
   @Bean("ragClient")
   public ChatClient ragClient(OpenAiChatModel model,
                            @Qualifier("loggerAdvisor") Advisor loggerAdvisor,
                            @Qualifier("messageWindowAdvisor") Advisor messageWindowAdvisor) {
       return ChatClient.builder(model)
            .defaultAdvisors(loggerAdvisor, messageWindowAdvisor)
            .build();
}
}
