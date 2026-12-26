package com.branch.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.time.Duration;

@Component
@Data
@ConfigurationProperties(prefix = "jwt")
public class JwtProperties {
    private String secretKey;
    /**
     * 访问令牌有效期，yml 中纯数字按毫秒解析（如 864000000 = 10 天），也可写 2h、3d
     */
    private Duration ttl;
    /**
     * 刷新令牌有效期，规则同 ttl
     */
    private Duration refreshTtl;
}
