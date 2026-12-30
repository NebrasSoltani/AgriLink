package com.agrilink.usermanagementservice.enumeration;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Role metier d'un utilisateur AgriLink")
public enum UserRole {
    AGRICULTEUR,
    CLIENT,
    TRANSPORTEUR,
    RESPONSABLE_COOPERATIVE,
    RESPONSABLE_QUALITE,
    ADMIN
}