package com.preplab.bff.security.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

import com.preplab.bff.exception.dto.ApiErrorResponse;

import tools.jackson.databind.ObjectMapper;

@Configuration
public class SecurityConfig {

    private final ObjectMapper objectMapper;
    private static final String UNAUTHORIZED_MESSAGE = "Unauthorized access. Please provide valid credentials.";
    private static final String ACCESS_DENIED_MESSAGE = "Access denied. You do not have permission to access this resource.";

    public SecurityConfig(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests(authorize -> authorize
                        .requestMatchers(
                                "/actuator/health",
                                "/actuator/health/**",
                                "/api/v1/hello"
                        ).permitAll()
                        .anyRequest().authenticated()
                )
                .httpBasic(basic -> basic.disable())
                .formLogin(form -> form.disable())
                .exceptionHandling(exception -> exception
                        .authenticationEntryPoint((request, response, authException) -> {
                            ApiErrorResponse errorResponse = buildApiErrorResponse(HttpStatus.UNAUTHORIZED, UNAUTHORIZED_MESSAGE, request.getRequestURI());
                            response.setStatus(HttpStatus.UNAUTHORIZED.value());
                            response.setContentType(MediaType.APPLICATION_JSON_VALUE);

                            objectMapper.writeValue(response.getOutputStream(), errorResponse);
                        })
                        .accessDeniedHandler(((request, response, accessDeniedException) -> {
                            ApiErrorResponse errorResponse = buildApiErrorResponse(HttpStatus.FORBIDDEN, ACCESS_DENIED_MESSAGE, request.getRequestURI());
                            response.setStatus(HttpStatus.FORBIDDEN.value());
                            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
                            objectMapper.writeValue(response.getOutputStream(), errorResponse);
                        }))
                );

        return http.build();
    }

    private ApiErrorResponse buildApiErrorResponse(HttpStatus status, String message, String path) {
        return new ApiErrorResponse(
                java.time.Instant.now(),
                status.value(),
                status.getReasonPhrase(),
                message,
                path
        );
    }
}
