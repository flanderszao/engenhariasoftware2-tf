package com.engsoft2.api_gateway;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.http.HttpHeaders;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.ReactiveSecurityContextHolder;
import org.springframework.security.oauth2.client.ReactiveOAuth2AuthorizedClientService;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClient;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;

import reactor.core.publisher.Mono;

@Component
public class TokenRelayFilter implements GlobalFilter {

    @Autowired
    private ReactiveOAuth2AuthorizedClientService authorizedClientService;

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        return ReactiveSecurityContextHolder.getContext()
            .map(ctx -> ctx.getAuthentication())
            .flatMap(auth -> addTokenAndContinue(auth, exchange, chain))
            .switchIfEmpty(chain.filter(exchange));
    }

    private Mono<Void> addTokenAndContinue(Authentication auth, ServerWebExchange exchange, GatewayFilterChain chain) {
        if (auth instanceof OAuth2AuthenticationToken oauth2) {
            String registrationId = oauth2.getAuthorizedClientRegistrationId();
            String principalName = oauth2.getName();

            return authorizedClientService.loadAuthorizedClient(registrationId, principalName)
                .flatMap(client -> {
                    if (client != null && client.getAccessToken() != null) {
                        String token = client.getAccessToken().getTokenValue();
                        ServerHttpRequest request = exchange.getRequest().mutate()
                            .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                            .build();
                        return chain.filter(exchange.mutate().request(request).build());
                    }
                    return chain.filter(exchange);
                })
                .switchIfEmpty(chain.filter(exchange));
        }
        return chain.filter(exchange);
    }
}
