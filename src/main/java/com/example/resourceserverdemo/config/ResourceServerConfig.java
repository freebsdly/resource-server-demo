package com.example.resourceserverdemo.config;

import com.example.resourceserverdemo.api.ApiBody;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.MediaType;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;
import org.springframework.security.web.util.matcher.OrRequestMatcher;

import java.io.IOException;

@Configuration
@EnableWebSecurity
public class ResourceServerConfig
{

    @Bean
    @Order(3)
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception
    {
        // 资源服务器处理除了授权服务器和Swagger相关路径之外的所有请求
        http
                .securityMatcher(new OrRequestMatcher(
                        PathPatternRequestMatcher.withDefaults().matcher("/api/**")
                ))
                .authorizeHttpRequests(authorize -> authorize
                        .requestMatchers("/swagger-ui/**", "/v3/api-docs/**", "/login").permitAll()
                        .requestMatchers("/api/auth/token").permitAll()
                        .anyRequest().authenticated())
                .oauth2ResourceServer(oauth2 -> oauth2
                        .jwt(Customizer.withDefaults())
                        .authenticationEntryPoint(new CustomBearerTokenAuthenticationEntryPoint()))
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS));

        return http.build();
    }

    /**
     * 自定义认证入口点，用于返回统一格式的错误响应
     */
    private static class CustomBearerTokenAuthenticationEntryPoint implements AuthenticationEntryPoint
    {
        private final ObjectMapper objectMapper = new ObjectMapper();

        @Override
        public void commence(HttpServletRequest request, HttpServletResponse response,
                AuthenticationException authException)
                throws IOException
        {
            String errorMessage = "认证失败";
            int errorCode = 300;

            // 处理具体的OAuth2异常
            if (authException instanceof OAuth2AuthenticationException) {
                OAuth2Error error = ((OAuth2AuthenticationException) authException).getError();
                errorMessage = error.getDescription() != null ? error.getDescription() : error.getErrorCode();
                // 可以根据不同的错误代码设置不同的业务错误码
                switch (error.getErrorCode()) {
                    case "invalid_token" -> errorCode = 301;
                    case "insufficient_scope" -> errorCode = 302;
                }
            }

            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
            response.setCharacterEncoding("UTF-8");
            // 添加标准的WWW-Authenticate头
            response.addHeader("WWW-Authenticate", "Bearer realm=\"api\"");

            ApiBody<Void> body = ApiBody.failure(errorCode, errorMessage);
            response.getWriter().print(objectMapper.writeValueAsString(body));
        }
    }
}