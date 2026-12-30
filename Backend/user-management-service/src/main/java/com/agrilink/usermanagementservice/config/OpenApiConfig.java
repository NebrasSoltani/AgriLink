package com.agrilink.usermanagementservice.config;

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
                title = "MS1 - User Management Service",
                version = "1.0.0",
                description = "API de gestion des profils utilisateurs AgriLink (accessible via l'API Gateway sur `/api/ms1/**`). "
                        + "L'authentification, les identites et les mots de passe sont geres par Keycloak (realm `agrilink`). "
                        + "Les endpoints proteges necessitent un jeton JWT Bearer dans l'en-tete `Authorization: Bearer <token>`."
        ),
        servers = {
                @Server(url = "http://localhost:9000", description = "API Gateway (recommande)"),
                @Server(url = "http://localhost:8083", description = "Acces direct MS1 (dev)")
        }
)
@SecurityScheme(
        name = "bearerAuth",
        type = SecuritySchemeType.HTTP,
        scheme = "bearer",
        bearerFormat = "JWT",
        in = SecuritySchemeIn.HEADER,
        description = "Jeton d'acces JWT emis par Keycloak (realm `agrilink`). Saisir uniquement le jeton (le prefixe `Bearer ` est ajoute automatiquement)."
)
public class OpenApiConfig {
}