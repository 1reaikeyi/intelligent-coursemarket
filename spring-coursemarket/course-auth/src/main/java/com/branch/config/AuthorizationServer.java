package com.branch.config;

import com.branch.properties.JwtProperties;
import com.branch.properties.PathProperties;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.MediaType;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.core.AuthorizationGrantType;
import org.springframework.security.oauth2.core.ClientAuthenticationMethod;
import org.springframework.security.oauth2.core.oidc.OidcScopes;
import org.springframework.security.oauth2.server.authorization.client.InMemoryRegisteredClientRepository;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClient;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClientRepository;
import org.springframework.security.oauth2.server.authorization.config.annotation.web.configurers.OAuth2AuthorizationServerConfigurer;
import org.springframework.security.oauth2.server.authorization.settings.ClientSettings;
import org.springframework.security.oauth2.server.authorization.settings.TokenSettings;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.LoginUrlAuthenticationEntryPoint;
import org.springframework.security.web.util.matcher.MediaTypeRequestMatcher;

import java.util.UUID;


/**
 * 注册第三方客户端，暴露授权码、客户端凭证、刷新令牌等 OAuth2 端点。
 */
@Configuration
@EnableWebSecurity
public class AuthorizationServer {

    @Autowired
    private PathProperties pathProperties;
    /**
     * 拦截 /oauth2/authorize、/oauth2/token、/oauth2/jwks、/oauth2/revoke、/oauth2/introspect 及 OIDC 端点
     */
    @Bean
    @Order(1)
    public SecurityFilterChain authorizationServerSecurityFilterChain(HttpSecurity http) throws Exception {
        OAuth2AuthorizationServerConfigurer authorizationServerConfigurer =
                OAuth2AuthorizationServerConfigurer.authorizationServer();

        http
                .securityMatcher(authorizationServerConfigurer.getEndpointsMatcher())
                // 开启 OpenID Connect 1.0（支持 id_token 与 /userinfo）
                .with(authorizationServerConfigurer, authorizationServer -> authorizationServer.oidc(Customizer.withDefaults()))
                .authorizeHttpRequests(authorize -> authorize.anyRequest().authenticated())
                // 浏览器访问授权页未登录时跳转登录页，接口调用方则返回 JSON 未认证异常
                .exceptionHandling(exceptions -> exceptions
                        .defaultAuthenticationEntryPointFor(
                                new LoginUrlAuthenticationEntryPoint(pathProperties.getLogin()),
                                new MediaTypeRequestMatcher(MediaType.TEXT_HTML)));

        return http.build();
    }

    /**
     * 外部应用令牌有效期：客户端凭证、授权码、刷新令牌
     */
    @Bean
    public TokenSettings tokenSettings(JwtProperties jwtProperties) {
        return TokenSettings.builder()
                .accessTokenTimeToLive(jwtProperties.getTtl())
                .refreshTokenTimeToLive(jwtProperties.getRefreshTtl())
                .reuseRefreshTokens(true)
                .build();
    }

    /**
     * 客户端注册信息，内存存储。原配置为 client_id/secret 均为 XcWebApp
     */
    @Bean
    public RegisteredClientRepository registeredClientRepository(PasswordEncoder passwordEncoder,
                                                                 TokenSettings tokenSettings) {
        RegisteredClient registeredClient = RegisteredClient.withId(UUID.randomUUID().toString())
                .clientId("WebApp")
                .clientSecret(passwordEncoder.encode("WebApp"))
                .clientAuthenticationMethods(methods -> {
                    methods.add(ClientAuthenticationMethod.CLIENT_SECRET_BASIC);
                    methods.add(ClientAuthenticationMethod.CLIENT_SECRET_POST);
                })
                // 注意：新版授权服务器已不支持 password 与 implicit 模式
                .authorizationGrantTypes(types -> {
                    types.add(AuthorizationGrantType.AUTHORIZATION_CODE);
                    types.add(AuthorizationGrantType.CLIENT_CREDENTIALS);
                    types.add(AuthorizationGrantType.REFRESH_TOKEN);
                })
                .redirectUris(uris -> uris.add("http://localhost:8080/login"))
                .scopes(scopes -> {
                    scopes.add(OidcScopes.OPENID);
                    scopes.add("all");
                })
                .tokenSettings(tokenSettings)
                // 需要用户手动确认授权，不自动放行
                .clientSettings(ClientSettings.builder().requireAuthorizationConsent(true).build())
                .build();

        return new InMemoryRegisteredClientRepository(registeredClient);
    }
}
