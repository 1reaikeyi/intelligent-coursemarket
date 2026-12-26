package com.branch.config;

import com.branch.properties.PathProperties;
import com.branch.properties.SecurityProperties;
import cn.hutool.json.JSONUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.security.web.authentication.LoginUrlAuthenticationEntryPoint;
import org.springframework.security.web.util.matcher.MediaTypeRequestMatcher;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * course整个服务令牌校验： 
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@Slf4j
public class WebSecurityConfig {

    private final SecurityProperties securityProperties;
    private final PathProperties pathProperties;

    public WebSecurityConfig(PathProperties pathProperties,SecurityProperties securityProperties) {
        this.pathProperties = pathProperties;
        this.securityProperties = securityProperties;
    }

    //密码加密
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    //认证管理器：表单登录与登录接口共用，由 LoginUserDetailsService + PasswordEncoder 装配
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration configuration) throws Exception {
        return configuration.getAuthenticationManager();
    }

    /**
     * 通用安全链：本系统用户表单登录（账号密码认证）+ 接口 JWT 验签 + CORS + 401/403 JSON 响应。
     * 优先级低于 AuthorizationServer 中的外部应用授权端点链（@Order(1)）
     */
    @Bean
    @Order(2)
    public SecurityFilterChain defaultSecurityFilterChain(HttpSecurity http) throws Exception {
        http
                // 跨域
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                // 前后端分离 + Bearer Token，无 Cookie 会话，关闭 CSRF
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(authorize -> authorize
                        // 预检请求直接放行
                        // 白名单从配置文件 security.white-list 读取
                        // 其余接口必须认证
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                        .requestMatchers(securityProperties.getWhiteList().toArray(new String[0])).permitAll()
                        .anyRequest().authenticated())
                // 资源服务器：校验 Authorization: Bearer <token>
                .oauth2ResourceServer(oauth2 -> oauth2
                        .jwt(Customizer.withDefaults())
                        .authenticationEntryPoint(authenticationEntryPoint()))
                .exceptionHandling(exceptions -> exceptions
                        .authenticationEntryPoint(authenticationEntryPoint())
                        .accessDeniedHandler(accessDeniedHandler())
                        // 浏览器访问页面未登录时跳转登录页
                        .defaultAuthenticationEntryPointFor(
                                new LoginUrlAuthenticationEntryPoint(pathProperties.getLogin()),
                                new MediaTypeRequestMatcher(MediaType.TEXT_HTML)))
                // 处理地址与登录接口 /login 区分开，避免 UsernamePasswordAuthenticationFilter 拦截自定义登录请求
                .formLogin(form -> form.loginProcessingUrl("/form-login"))
               
                .logout(logout -> logout.disable());

        return http.build();
    }

    /**
     * CORS 配置：允许所有来源、常用方法与请求头，并允许携带凭证
     */
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        // allowCredentials=true 时不能使用 "*"，需用 originPatterns
        configuration.setAllowedOriginPatterns(List.of("*"));
        configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "PATCH", "OPTIONS"));
        configuration.setAllowedHeaders(List.of("*"));
        configuration.setExposedHeaders(List.of("Authorization", "Content-Disposition"));
        configuration.setAllowCredentials(true);
        configuration.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }

    //401未认证异常处理
    @Bean
    public AuthenticationEntryPoint authenticationEntryPoint() {
        return new AuthenticationEntryPoint() {
            @Override
            public void commence(
                HttpServletRequest request,
                HttpServletResponse response,
                AuthenticationException authException) throws IOException, ServletException {
                log.debug("未认证请求: {}, 异常: {}", request.getRequestURI(), authException.getMessage());
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                response.setContentType("application/json;charset=UTF-8");
                Map<String, Object> result = new HashMap<>();
                result.put("code", 401);
                result.put("message", "账户暂时不存在，重新登录");
                response.getWriter().write(JSONUtil.toJsonStr(result));
            }
        };
    }

    //403无权限异常处理
    @Bean
    public AccessDeniedHandler accessDeniedHandler() {
        return (request, response, accessDeniedException) -> {
            log.debug("无权限请求: {}, 异常: {}", request.getRequestURI(), accessDeniedException.getMessage());
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            response.setContentType("application/json;charset=UTF-8");
            Map<String, Object> result = new HashMap<>();
            result.put("code", 403);
            result.put("message", "无权限访问");
            response.getWriter().write(JSONUtil.toJsonStr(result));
        };
    }
}
