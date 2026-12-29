package com.agrilink.agriculturalmanagementservice.controller;

import com.agrilink.agriculturalmanagementservice.dto.NotificationCertificationDTO;
import com.agrilink.agriculturalmanagementservice.service.NotificationCertificationService;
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
public class NotificationCertificationController {

    private final NotificationCertificationService notificationCertificationService;

    public NotificationCertificationController(NotificationCertificationService notificationCertificationService) {
        this.notificationCertificationService = notificationCertificationService;
    }

    @GetMapping
    public ResponseEntity<List<NotificationCertificationDTO>> listerToutes() {
        return ResponseEntity.ok(notificationCertificationService.listerToutes());
    }

    @GetMapping("/agriculteur/{agriculteurId}")
    public ResponseEntity<List<NotificationCertificationDTO>> listerParAgriculteur(
            @PathVariable UUID agriculteurId
    ) {
        return ResponseEntity.ok(notificationCertificationService.listerParAgriculteur(agriculteurId));
    }

    @PatchMapping("/{id}/lue")
    public ResponseEntity<NotificationCertificationDTO> marquerCommeLue(@PathVariable UUID id) {
        return ResponseEntity.ok(notificationCertificationService.marquerCommeLue(id));
    }
}
