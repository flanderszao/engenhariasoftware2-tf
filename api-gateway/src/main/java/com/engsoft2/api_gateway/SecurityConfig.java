package com.engsoft2.api_gateway;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableReactiveMethodSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.web.server.SecurityWebFilterChain;

@Configuration
@EnableReactiveMethodSecurity
public class SecurityConfig {

    @Bean
    public SecurityWebFilterChain springSecurityFilterChain(ServerHttpSecurity http) {
        // Enable OAuth2 Login (OIDC SSO) and JWT Resource Server validation.
        http
            .authorizeExchange(exchanges -> exchanges
                // allow actuator and static endpoints
                .pathMatchers("/actuator/**", "/actuator/*").permitAll()
                // allow fallback and oauth2 callback endpoints
                .pathMatchers("/fallback/**", "/login/**", "/error").permitAll()
                // require authentication for everything else
                .anyExchange().authenticated()
            )
            .oauth2Login()
            .and()
            .oauth2ResourceServer(oauth2 -> oauth2.jwt())
            .csrf().disable();

        return http.build();
    }

}
