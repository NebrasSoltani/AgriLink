package com.agrilink.order.dto;

import com.agrilink.order.entity.OrderStatus;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record PendingDeliveryOrderResponse(
        @Schema(description = "Identifiant interne de la commande", example = "1")
        Long id,
        @Schema(description = "UUID externe de la commande à transmettre à MS4")
        UUID externalOrderId,
        @Schema(description = "Identifiant interne du client", example = "12")
        Long clientId,
        @Schema(description = "UUID Keycloak du client à transmettre à MS4")
        UUID externalCustomerId,
        @Schema(description = "Adresse de livraison enregistrée sur la commande")
        String deliveryAddress,
        @Schema(description = "Date de création locale")
        LocalDateTime dateCommande,
        @Schema(description = "Montant total en TND", example = "14.000")
        BigDecimal montantTotal,
        @Schema(description = "Statut de la commande (CONFIRMED, IN_PREPARATION ou SHIPPED)")
        OrderStatus statut,
        @Schema(description = "UUID de livraison MS4 si déjà associée (null si en attente de livraison)")
        UUID deliveryId
) {
}
