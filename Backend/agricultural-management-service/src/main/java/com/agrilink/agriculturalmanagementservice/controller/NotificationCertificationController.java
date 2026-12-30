package com.agrilink.agriculturalmanagementservice.controller;

import com.agrilink.agriculturalmanagementservice.dto.NotificationCertificationDTO;
import com.agrilink.agriculturalmanagementservice.exception.ErreurReponse;
import com.agrilink.agriculturalmanagementservice.service.NotificationCertificationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/ms2/notifications-certifications")
@Tag(name = "Notifications Certifications", description = "Gestion des notifications de certification reçues pour les récoltes")
@SecurityRequirement(name = "bearerAuth")
public class NotificationCertificationController {

    private final NotificationCertificationService notificationCertificationService;

    public NotificationCertificationController(NotificationCertificationService notificationCertificationService) {
        this.notificationCertificationService = notificationCertificationService;
    }

    @Operation(summary = "Lister toutes les notifications de certification", description = "Endpoint protégé par JWT Bearer.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Liste des notifications récupérée avec succès"),
            @ApiResponse(responseCode = "401", description = "Jeton JWT absent ou invalide"),
            @ApiResponse(responseCode = "403", description = "Accès interdit",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErreurReponse.class)))
    })
    @GetMapping
    public ResponseEntity<List<NotificationCertificationDTO>> listerToutes() {
        return ResponseEntity.ok(notificationCertificationService.listerToutes());
    }

    @Operation(summary = "Lister les notifications d'un agriculteur", description = "Endpoint protégé par JWT Bearer.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Liste des notifications de l'agriculteur récupérée"),
            @ApiResponse(responseCode = "401", description = "Jeton JWT absent ou invalide"),
            @ApiResponse(responseCode = "403", description = "Accès interdit",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErreurReponse.class)))
    })
    @GetMapping("/agriculteur/{agriculteurId}")
    public ResponseEntity<List<NotificationCertificationDTO>> listerParAgriculteur(
            @Parameter(description = "Identifiant UUID de l'agriculteur", required = true) @PathVariable UUID agriculteurId
    ) {
        return ResponseEntity.ok(notificationCertificationService.listerParAgriculteur(agriculteurId));
    }

    @Operation(summary = "Marquer une notification comme lue", description = "Endpoint protégé par JWT Bearer.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Notification marquée comme lue",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = NotificationCertificationDTO.class))),
            @ApiResponse(responseCode = "401", description = "Jeton JWT absent ou invalide"),
            @ApiResponse(responseCode = "403", description = "Accès interdit",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErreurReponse.class))),
            @ApiResponse(responseCode = "404", description = "Notification introuvable",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErreurReponse.class)))
    })
    @PatchMapping("/{id}/lue")
    public ResponseEntity<NotificationCertificationDTO> marquerCommeLue(
            @Parameter(description = "Identifiant UUID de la notification", required = true) @PathVariable UUID id) {
        return ResponseEntity.ok(notificationCertificationService.marquerCommeLue(id));
    }
}
