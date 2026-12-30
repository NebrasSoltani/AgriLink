package com.agrilink.agriculturalmanagementservice.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeIn;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.annotations.servers.Server;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
        info = @Info(
                title = "MS2 - Agricultural Management Service",
                version = "1.0.0",
                description = "API de gestion des produits agricoles, récoltes, offres, marketplace et notifications de certification AgriLink "
                        + "(accessible via l'API Gateway sur `/api/ms2/**`). "
                        + "Les endpoints protégés nécessitent un jeton JWT Bearer émis par Keycloak (realm `agrilink`) "
                        + "dans l'en-tête `Authorization: Bearer <token>`."
        ),
        servers = {
                @Server(url = "http://localhost:9000", description = "API Gateway (recommandé)"),
                @Server(url = "http://localhost:8082", description = "Accès direct MS2 (dev)")
        }
)
@SecurityScheme(
        name = "bearerAuth",
        type = SecuritySchemeType.HTTP,
        scheme = "bearer",
        bearerFormat = "JWT",
        in = SecuritySchemeIn.HEADER,
        description = "Jeton d'accès JWT émis par Keycloak (realm `agrilink`). Saisir uniquement le jeton (le préfixe `Bearer ` est ajouté automatiquement)."
)
public class OpenApiConfig {
}
