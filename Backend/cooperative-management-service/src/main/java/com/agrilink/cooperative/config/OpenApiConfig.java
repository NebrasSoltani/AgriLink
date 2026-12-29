package com.agrilink.cooperative.config;

import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
@SecurityScheme(
        name = "bearerAuth",
        type = SecuritySchemeType.HTTP,
        scheme = "bearer",
        bearerFormat = "JWT"
)
public class OpenApiConfig {

    @Bean
    public OpenAPI cooperativeOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("AgriLink - MS5 Cooperative Management Service API")
                        .description("API REST sécurisée (JWT Keycloak) de gestion des besoins clients, annonces de collecte et propositions de récolte")
                        .version("1.0.0"))
                .servers(List.of(
                        new Server().url("http://localhost:9000").description("API Gateway"),
                        new Server().url("/").description("Accès direct MS5")
                ))
                .addSecurityItem(new SecurityRequirement().addList("bearerAuth"));
    }
}
