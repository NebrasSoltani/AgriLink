package com.agrilink.agriculturalmanagementservice.dto;

import java.time.LocalDateTime;
import java.util.UUID;

public record NotificationCertificationDTO(
        UUID id,
        UUID recolteId,
        UUID agriculteurId,
        String nomCertification,
        String numeroCertification,
        String message,
        boolean lue,
        LocalDateTime recueLe
) {}
