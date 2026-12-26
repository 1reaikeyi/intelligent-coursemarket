package com.branch;

import com.branch.config.JWTConfig;
import com.branch.properties.JwtProperties;
import com.nimbusds.jose.jwk.source.JWKSource;
import com.nimbusds.jose.proc.SecurityContext;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.jose.jws.SignatureAlgorithm;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.security.oauth2.jwt.JwtValidationException;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.server.authorization.settings.TokenSettings;

import java.time.Duration;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * 令牌生成与解析测试：直接使用 JWTConfig 中的 JwtEncoder / JwtDecoder，不启动 Spring 容器
 */
class TokenJwtTest {

    private static final String SECRET_KEY = "huawei_secret_for_spring_security_generation_as_jwt_to_use_admin";

    private final JWTConfig JWTConfig = new JWTConfig();
    private final JwtProperties jwtProperties = buildJwtProperties(SECRET_KEY);
    private final JWKSource<SecurityContext> jwkSource = JWTConfig.jwkSource(jwtProperties);
    private final JwtEncoder jwtEncoder = JWTConfig.jwtEncoder(jwkSource);
    private final JwtDecoder jwtDecoder = JWTConfig.jwtDecoder(jwkSource);

    @Test
    @DisplayName("生成令牌后可以被解析出原始信息")
    void issueAndDecodeToken() {
        Instant now = Instant.now().truncatedTo(ChronoUnit.SECONDS);
        String token = issueToken("admin", now);

        // JWT 由 header.payload.signature 三段组成
        assertThat(token.split("\\.")).hasSize(3);

        Jwt jwt = jwtDecoder.decode(token);
        assertThat(jwt.getHeaders().get("alg")).isEqualTo(SignatureAlgorithm.RS256.getName());
        assertThat(jwt.getSubject()).isEqualTo("admin");
        assertThat(jwt.getIssuer().toString()).isEqualTo("http://localhost:2803/auth");
        assertThat(jwt.getClaimAsStringList("scope")).containsExactly("all");
        assertThat(jwt.getIssuedAt()).isEqualTo(now);
        assertThat(jwt.getExpiresAt()).isEqualTo(now.plus(jwtProperties.getTtl()));
    }

    @Test
    @DisplayName("令牌签名被篡改后解析失败")
    void decodeTamperedToken() {
        String token = issueToken("admin", Instant.now());
        char lastChar = token.charAt(token.length() - 1);
        String tampered = token.substring(0, token.length() - 1) + (lastChar == 'A' ? 'B' : 'A');

        assertThatThrownBy(() -> jwtDecoder.decode(tampered)).isInstanceOf(JwtException.class);
    }

    @Test
    @DisplayName("已过期的令牌解析失败")
    void decodeExpiredToken() {
        Instant now = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer("http://localhost:2803/auth")
                .subject("admin")
                .issuedAt(now.minus(jwtProperties.getTtl()))
                .expiresAt(now.minusSeconds(60))
                .build();
        String token = jwtEncoder.encode(
                JwtEncoderParameters.from(JwsHeader.with(SignatureAlgorithm.RS256).build(), claims)).getTokenValue();

        assertThatThrownBy(() -> jwtDecoder.decode(token))
                .isInstanceOf(JwtValidationException.class)
                .hasMessageContaining("expired");
    }

    @Test
    @DisplayName("秘钥相同则其他实例可验签，秘钥不同则验签失败")
    void sameSecretKeyInteroperable() {
        String token = issueToken("admin", Instant.now());

        JwtDecoder sameSecretDecoder = JWTConfig.jwtDecoder(
                JWTConfig.jwkSource(buildJwtProperties(SECRET_KEY)));
        assertThat(sameSecretDecoder.decode(token).getSubject()).isEqualTo("admin");

        JwtDecoder otherSecretDecoder = JWTConfig.jwtDecoder(
                JWTConfig.jwkSource(buildJwtProperties(SECRET_KEY + "_other")));
        assertThatThrownBy(() -> otherSecretDecoder.decode(token)).isInstanceOf(JwtException.class);
    }

    @Test
    @DisplayName("令牌有效期读取 jwt.ttl 与 jwt.refresh-ttl 配置")
    void tokenSettingsFromProperties() {
        TokenSettings tokenSettings = JWTConfig.tokenSettings(jwtProperties);

        assertThat(tokenSettings.getAccessTokenTimeToLive()).isEqualTo(jwtProperties.getTtl());
        assertThat(tokenSettings.getRefreshTokenTimeToLive()).isEqualTo(jwtProperties.getRefreshTtl());
        assertThat(tokenSettings.isReuseRefreshTokens()).isTrue();
    }

    private String issueToken(String subject, Instant issuedAt) {
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer("http://localhost:2803/auth")
                .subject(subject)
                .issuedAt(issuedAt)
                .expiresAt(issuedAt.plus(jwtProperties.getTtl()))
                .claim("scope", List.of("all"))
                .build();
        return jwtEncoder.encode(
                JwtEncoderParameters.from(JwsHeader.with(SignatureAlgorithm.RS256).build(), claims)).getTokenValue();
    }

    private static JwtProperties buildJwtProperties(String secretKey) {
        JwtProperties properties = new JwtProperties();
        properties.setSecretKey(secretKey);
        properties.setTtl(Duration.ofHours(2));
        properties.setRefreshTtl(Duration.ofDays(3));
        return properties;
    }
}
