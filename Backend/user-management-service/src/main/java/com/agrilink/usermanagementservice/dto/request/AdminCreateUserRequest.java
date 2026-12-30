
package com.agrilink.usermanagementservice.dto.request;

import com.agrilink.usermanagementservice.enumeration.UserRole;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Schema(description = "Donnees de creation d'un responsable par un administrateur")
public record AdminCreateUserRequest(

        @Schema(description = "Nom d'utilisateur unique dans Keycloak", example = "resp_qualite1")
        @NotBlank
        @Size(max = 100)
        String username,

        @Schema(description = "Adresse email du compte", example = "qualite1@agrilink.tn")
        @NotBlank
        @Email
        @Size(max = 150)
        String email,

        @Schema(description = "Mot de passe initial (8 caracteres minimum)", example = "SecurePass123!")
        @NotBlank
        @Size(min = 8, max = 100)
        String password,

        @Schema(description = "Prenom", example = "Sami")
        @NotBlank
        @Size(max = 100)
        String firstName,

        @Schema(description = "Nom de famille", example = "Trabelsi")
        @NotBlank
        @Size(max = 100)
        String lastName,

        @Schema(description = "Numero de telephone", example = "23456789")
        @Size(max = 20)
        String phone,

        @Schema(description = "Adresse", example = "Tunis")
        @Size(max = 255)
        String address,

        @Schema(
                description = "Role attribue au responsable (RESPONSABLE_COOPERATIVE ou RESPONSABLE_QUALITE uniquement)",
                example = "RESPONSABLE_QUALITE",
                allowableValues = {"RESPONSABLE_COOPERATIVE", "RESPONSABLE_QUALITE"}
        )
        @NotNull
        UserRole userRole
) {
    @Override
    public String toString() {
        return "AdminCreateUserRequest[username=" + username
                + ", userRole=" + userRole + "]";
    }
}
