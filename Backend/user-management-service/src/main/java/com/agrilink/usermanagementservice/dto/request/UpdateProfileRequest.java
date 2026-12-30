
package com.agrilink.usermanagementservice.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "Donnees de mise a jour du profil personnel (synchronisees avec Keycloak et H2)")
public record UpdateProfileRequest(

        @Schema(description = "Prenom de l'utilisateur", example = "Yosr")
        @NotBlank(message = "First name is required")
        @Size(max = 100)
        String firstName,

        @Schema(description = "Nom de famille de l'utilisateur", example = "Ben Ammar")
        @NotBlank(message = "Last name is required")
        @Size(max = 100)
        String lastName,

        @Schema(description = "Numero de telephone", example = "22123456")
        @Size(max = 20)
        String phone,

        @Schema(description = "Adresse postale", example = "Nabeul, Tunisie")
        @Size(max = 255)
        String address

) {
}
