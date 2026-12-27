package com.agrilink.usermanagementservice.dto.response;

public record UserPublicNameResponse(
        String keycloakId,
        String lastName
) {
}
