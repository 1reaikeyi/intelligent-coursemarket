package com.branch.config;

import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.client.advisor.api.Advisor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SpringAiConfig {
    /**
     * 日志记录器
     */
    @Bean
    public Advisor loggerAdvisor() {
        return SimpleLoggerAdvisor.builder()
                .order(1)
                .build();
    }

}
