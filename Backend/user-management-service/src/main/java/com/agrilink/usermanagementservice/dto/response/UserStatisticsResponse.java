package com.agrilink.usermanagementservice.dto.response;

import com.agrilink.usermanagementservice.enumeration.UserRole;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.Map;

@Schema(description = "Statistiques globales des utilisateurs par role")
public record UserStatisticsResponse(
        @Schema(description = "Nombre total d'utilisateurs", example = "42")
        long totalUsers,
        @Schema(description = "Repartition du nombre d'utilisateurs par role")
        Map<UserRole, Long> byRole
) {
}