package com.branch.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * @description 安全配置，对应配置文件中的 security 前缀
 */
@Component
@Data
@ConfigurationProperties(prefix = "security")
public class SecurityProperties {

    /**
     * 无需认证即可访问的路径，对应 security.white-list
     */
    private List<String> whiteList = new ArrayList<>();
}
