package com.branch.config;

import jakarta.annotation.PostConstruct;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.util.StreamUtils;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.atomic.AtomicReference;

@Slf4j
@Getter
@Configuration
@RequiredArgsConstructor
public class SystemPromptConfig {


    @Value("${prompt.system.route-agent.file}")
    private String routeAgentFilePath;
    @Value("${prompt.system.id-agent.file}")
    private String idAgentFilePath;
    @Value("${prompt.system.price-agent.file}")
    private String priceAgentFilePath;
    @Value("${prompt.system.context-agent.file}")
    private String contextAgentFilePath;
    @Value("${prompt.system.comprehensive-agent.file}")
    private String comprehensiveAgentFilePath;


    private final AtomicReference<String> routeAgentSystemMessage = new AtomicReference<>();
    private final AtomicReference<String> idAgentSystemMessage = new AtomicReference<>();
    private final AtomicReference<String> priceAgentSystemMessage = new AtomicReference<>();
    private final AtomicReference<String> contextAgentSystemMessage = new AtomicReference<>();
    private final AtomicReference<String> comprehensiveAgentSystemMessage = new AtomicReference<>();
    @PostConstruct
    public void init() {

        loadRouteAgentConfig();
        loadIdAgentConfig();
        loadPriceAgentConfig();
        loadContextAgentConfig();
        loadKnowledgeConfig();
    }


    private void loadRouteAgentConfig() {
        try {
            // 加载路由代理系统消息文件，路径配置在 application.yml 中
            ClassPathResource resource = new ClassPathResource(routeAgentFilePath.replace("classpath:", ""));
            String content = StreamUtils.copyToString(resource.getInputStream(), StandardCharsets.UTF_8);
            routeAgentSystemMessage.set(content);
            log.info("成功加载路由agent系统消息文件: {}, 内容长度: {} 字符", routeAgentFilePath, content.length());
        } catch (IOException e) {
            log.error("加载路由agent系统消息文件失败: {}", routeAgentFilePath, e);
            routeAgentSystemMessage.set("");
        }
    }
    private void loadIdAgentConfig() {
        try {
            // 加载id智能体系统消息文件，路径配置在 application.yml 中
            ClassPathResource resource = new ClassPathResource(idAgentFilePath.replace("classpath:", ""));
            String content = StreamUtils.copyToString(resource.getInputStream(), StandardCharsets.UTF_8);
            idAgentSystemMessage.set(content);
            log.info("成功加载推荐agent系统消息文件: {}, 内容长度: {} 字符", idAgentFilePath, content.length());
        } catch (IOException e) {
            log.error("加载idagent系统消息文件失败: {}", idAgentFilePath, e);
            idAgentSystemMessage.set("");
        }
    }
    private void loadPriceAgentConfig() {
        try {
            // 加载价格智能体系统消息文件，路径配置在 application.yml 中
            ClassPathResource resource = new ClassPathResource(priceAgentFilePath.replace("classpath:", ""));
            String content = StreamUtils.copyToString(resource.getInputStream(), StandardCharsets.UTF_8);
            priceAgentSystemMessage.set(content);
            log.info("成功加载价格agent系统消息文件: {}, 内容长度: {} 字符", priceAgentFilePath, content.length());
        } catch (IOException e) {
            log.error("加载价格agent系统消息文件失败: {}", priceAgentFilePath, e);
            priceAgentSystemMessage.set("");
        }
    }
    private void loadContextAgentConfig() {
        try {
            // 加载上下文智能体系统消息文件，路径配置在 application.yml 中
            ClassPathResource resource = new ClassPathResource(contextAgentFilePath.replace("classpath:", ""));
            String content = StreamUtils.copyToString(resource.getInputStream(), StandardCharsets.UTF_8);
            contextAgentSystemMessage.set(content);
            log.info("成功加载上下文agent系统消息文件: {}, 内容长度: {} 字符", contextAgentFilePath, content.length());
        } catch (IOException e) {
            log.error("加载上下文agent系统消息文件失败: {}", contextAgentFilePath, e);
            contextAgentSystemMessage.set("");
        }
    }
    private void loadKnowledgeConfig() {
        try {
            // 加载知识智能体系统消息文件，路径配置在 application.yml 中
            ClassPathResource resource = new ClassPathResource(comprehensiveAgentFilePath.replace("classpath:", ""));
            String content = StreamUtils.copyToString(resource.getInputStream(), StandardCharsets.UTF_8);
            comprehensiveAgentSystemMessage.set(content);
            log.info("成功加载知识agent系统消息文件: {}, 内容长度: {} 字符", comprehensiveAgentFilePath, content.length());
        } catch (IOException e) {
            log.error("加载知识agent系统消息文件失败: {}", comprehensiveAgentFilePath, e);
            comprehensiveAgentSystemMessage.set("");
        }
    }

}