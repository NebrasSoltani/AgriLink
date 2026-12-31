package com.agrilink.order.client;

import feign.RequestInterceptor;
import org.springframework.context.annotation.Bean;
import org.springframework.http.HttpHeaders;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

/**
 * Configuration Feign dédiée à Ms2CatalogClient (sans @Configuration global)
 * pour propager l'en-tête Authorization: Bearer vers les endpoints protégés de MS2.
 */
public class Ms2CatalogFeignConfig {

    @Bean
    public RequestInterceptor ms2BearerTokenRequestInterceptor() {
        return template -> {
            if (RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes attributes) {
                String authorization = attributes.getRequest().getHeader(HttpHeaders.AUTHORIZATION);
                if (authorization != null && !authorization.isBlank()) {
                    template.header(HttpHeaders.AUTHORIZATION, authorization.trim());
                }
            }
        };
    }
}
