package com.agrilink.agriculturalmanagementservice.service;

import com.agrilink.agriculturalmanagementservice.dto.NotificationCertificationDTO;

import java.util.List;
import java.util.UUID;

public interface NotificationCertificationService {

    NotificationCertificationDTO enregistrerDepuisMessage(String message);

    List<NotificationCertificationDTO> listerToutes();

    List<NotificationCertificationDTO> listerParAgriculteur(UUID agriculteurId);

    NotificationCertificationDTO marquerCommeLue(UUID id);
}
