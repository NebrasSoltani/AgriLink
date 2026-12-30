package com.agrilink.usermanagementservice.dto.response;

import com.agrilink.usermanagementservice.enumeration.UserRole;
import com.agrilink.usermanagementservice.enumeration.UserStatus;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;

@Schema(description = "Representation complete d'un profil utilisateur AgriLink")
public record UserResponse(
        @Schema(description = "Identifiant interne H2", example = "1")
        Long id,
        @Schema(description = "Identifiant unique Keycloak (sub du JWT)", example = "a3f5c8e2-9d4b-4a1e-8c7d-1234567890ab")
        String keycloakId,
        @Schema(description = "Prenom", example = "Yosr")
        String firstName,
        @Schema(description = "Nom de famille", example = "Ben Ammar")
        String lastName,
        @Schema(description = "Numero de telephone", example = "22123456")
        String phone,
        @Schema(description = "Adresse", example = "Nabeul")
        String address,
        @Schema(description = "Role metier", example = "AGRICULTEUR")
        UserRole userRole,
        @Schema(description = "Statut du compte", example = "ACTIVE")
        UserStatus status,
        @Schema(description = "Date de creation du profil")
        LocalDateTime createdAt,
        @Schema(description = "Date de derniere modification")
        LocalDateTime updatedAt
) {
}