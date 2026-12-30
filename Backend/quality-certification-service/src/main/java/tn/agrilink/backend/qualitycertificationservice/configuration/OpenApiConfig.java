package tn.agrilink.backend.qualitycertificationservice.configuration;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeIn;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.annotations.servers.Server;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
        info = @Info(
                title = "MS6 - Quality & Certification Service",
                version = "1.0.0",
                description = "API de gestion des controles qualite, certifications agricoles, suivis des recoltes "
                        + "et generation de rapports PDF (accessible via l'API Gateway sur `/api/qualite-agricole/**`). "
                        + "Les endpoints proteges necessitent un jeton JWT Bearer emis par Keycloak (realm `agrilink`) "
                        + "dans l'en-tete `Authorization: Bearer <token>`. Les endpoints sous `/api/qualite-agricole/public/**` sont publics."
        ),
        servers = {
                @Server(url = "http://localhost:9000", description = "API Gateway (recommande)"),
                @Server(url = "http://localhost:8086", description = "Acces direct MS6 (dev)")
        },
        security = @SecurityRequirement(name = "bearerAuth")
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
