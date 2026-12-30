package com.agrilink.usermanagementservice.enumeration;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Statut du profil utilisateur")
public enum UserStatus {
    ACTIVE,
    INACTIVE
}