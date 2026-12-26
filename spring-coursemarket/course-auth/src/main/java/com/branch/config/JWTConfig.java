package com.branch.config;

import com.branch.properties.JwtProperties;
import com.branch.service.login.LoginTokenStore;
import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.RSAKey;
import com.nimbusds.jose.jwk.source.ImmutableJWKSet;
import com.nimbusds.jose.jwk.source.JWKSource;
import com.nimbusds.jose.proc.SecurityContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtValidationException;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.security.oauth2.server.authorization.config.annotation.web.configuration.OAuth2AuthorizationServerConfiguration;

import java.nio.charset.StandardCharsets;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.SecureRandom;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.util.List;
import java.util.UUID;

/**
 * JWT 基础设施：签名密钥源、编码器与解码器。
 */
@Configuration
public class JWTConfig {

    /**
     * JWT 签名密钥源，授权服务器用它签发令牌，并通过 /oauth2/jwks 端点暴露公钥给资源服务器验签。
     * 密钥对由 jwt.secret-key 派生，保证重启、多实例下密钥一致
     */
    @Bean
    public JWKSource<SecurityContext> jwkSource(JwtProperties jwtProperties) {
        String secretKey = jwtProperties.getSecretKey();
        KeyPair keyPair = null;
        try {
            SecureRandom secureRandom = SecureRandom.getInstance("SHA1PRNG");
            secureRandom.setSeed(secretKey.getBytes(StandardCharsets.UTF_8));
            KeyPairGenerator keyPairGenerator = KeyPairGenerator.getInstance("RSA");
            keyPairGenerator.initialize(2048, secureRandom);
            keyPair  = keyPairGenerator.generateKeyPair();
        } catch (Exception ex) {
            throw new IllegalStateException("生成 RSA 密钥对失败", ex);
        }

        RSAPublicKey publicKey = (RSAPublicKey) keyPair.getPublic();
        RSAPrivateKey privateKey = (RSAPrivateKey) keyPair.getPrivate();
        RSAKey rsaKey = new RSAKey.Builder(publicKey)
                .privateKey(privateKey)
                // kid 同样由秘钥派生，重启后保持不变
                .keyID(UUID.nameUUIDFromBytes(secretKey.getBytes(StandardCharsets.UTF_8)).toString())
                .build();
        return new ImmutableJWKSet<>(new JWKSet(rsaKey));
    }

    /**
     * JWT 解码器：先校验令牌签名与有效期，再校验是否为该用户当前有效令牌（Redis 记录比对）
     */
    @Bean
    public JwtDecoder jwtDecoder(JWKSource<SecurityContext> jwkSource, LoginTokenStore loginTokenStore) {
        JwtDecoder delegate = OAuth2AuthorizationServerConfiguration.jwtDecoder(jwkSource);
        return token -> {
            Jwt jwt = delegate.decode(token);
            if (!loginTokenStore.isValid(jwt.getSubject(), token)) {
                throw new JwtValidationException("令牌已失效，请重新登录",
                        List.of(new OAuth2Error("invalid_token", "token is not active", null)));
            }
            return jwt;
        };
    }

    /**
     * JWT 编码器：授权服务器签发令牌时使用
     */
    @Bean
    public JwtEncoder jwtEncoder(JWKSource<SecurityContext> jwkSource) {
        return new NimbusJwtEncoder(jwkSource);
    }

}
