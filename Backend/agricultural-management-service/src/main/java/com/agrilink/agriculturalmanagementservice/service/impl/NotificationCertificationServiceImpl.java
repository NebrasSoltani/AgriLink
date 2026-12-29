package com.agrilink.agriculturalmanagementservice.service.impl;

import com.agrilink.agriculturalmanagementservice.dto.NotificationCertificationDTO;
import com.agrilink.agriculturalmanagementservice.entity.NotificationCertification;
import com.agrilink.agriculturalmanagementservice.entity.Recolte;
import com.agrilink.agriculturalmanagementservice.exception.RessourceIntrouvableException;
import com.agrilink.agriculturalmanagementservice.repository.NotificationCertificationRepository;
import com.agrilink.agriculturalmanagementservice.repository.RecolteRepository;
import com.agrilink.agriculturalmanagementservice.service.NotificationCertificationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class NotificationCertificationServiceImpl implements NotificationCertificationService {

    private static final Logger log = LoggerFactory.getLogger(NotificationCertificationServiceImpl.class);

    // Format produit par MS6 (CertificationService.add) :
    // "Nouvelle certification créée : <nom> | Numéro : <numero> | Récolte : <uuid>"
    private static final Pattern MS6_MESSAGE_PATTERN = Pattern.compile(
            "Nouvelle certification créée\\s*:\\s*(.+?)\\s*\\|\\s*Numéro\\s*:\\s*(.+?)\\s*\\|\\s*Récolte\\s*:\\s*([0-9a-fA-F\\-]{36})"
    );

    private final NotificationCertificationRepository notificationRepository;
    private final RecolteRepository recolteRepository;

    public NotificationCertificationServiceImpl(
            NotificationCertificationRepository notificationRepository,
            RecolteRepository recolteRepository
    ) {
        this.notificationRepository = notificationRepository;
        this.recolteRepository = recolteRepository;
    }

    @Override
    @Transactional
    public NotificationCertificationDTO enregistrerDepuisMessage(String message) {
        String contenu = message == null ? "" : message.trim();
        if (contenu.length() > 1000) {
            contenu = contenu.substring(0, 1000);
        }

        String nomCertification = null;
        String numeroCertification = null;
        UUID recolteId = null;
        UUID agriculteurId = null;

        Matcher matcher = MS6_MESSAGE_PATTERN.matcher(contenu);
        if (matcher.find()) {
            nomCertification = matcher.group(1).trim();
            numeroCertification = matcher.group(2).trim();
            try {
                recolteId = UUID.fromString(matcher.group(3).trim());
            } catch (IllegalArgumentException ex) {
                log.warn("Identifiant de récolte invalide dans la notification MS6 : {}", matcher.group(3));
            }
        }

        if (recolteId != null) {
            agriculteurId = recolteRepository.findById(recolteId)
                    .map(Recolte::getAgriculteurId)
                    .orElse(null);
        }

        NotificationCertification notification = new NotificationCertification(
                recolteId,
                agriculteurId,
                nomCertification,
                numeroCertification,
                contenu
        );

        NotificationCertification saved = notificationRepository.save(notification);
        log.info(
                "Notification de certification persistée : id={}, recolteId={}, agriculteurId={}",
                saved.getId(),
                saved.getRecolteId(),
                saved.getAgriculteurId()
        );
        return toDTO(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<NotificationCertificationDTO> listerToutes() {
        return notificationRepository.findAllByOrderByRecueLeDesc()
                .stream()
                .map(this::toDTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<NotificationCertificationDTO> listerParAgriculteur(UUID agriculteurId) {
        return notificationRepository.findByAgriculteurIdOrderByRecueLeDesc(agriculteurId)
                .stream()
                .map(this::toDTO)
                .toList();
    }

    @Override
    @Transactional
    public NotificationCertificationDTO marquerCommeLue(UUID id) {
        NotificationCertification notification = notificationRepository.findById(id)
                .orElseThrow(() -> new RessourceIntrouvableException(
                        "Notification de certification introuvable avec l'ID : " + id
                ));
        notification.marquerCommeLue();
        return toDTO(notificationRepository.save(notification));
    }

    private NotificationCertificationDTO toDTO(NotificationCertification entity) {
        return new NotificationCertificationDTO(
                entity.getId(),
                entity.getRecolteId(),
                entity.getAgriculteurId(),
                entity.getNomCertification(),
                entity.getNumeroCertification(),
                entity.getMessage(),
                entity.isLue(),
                entity.getRecueLe()
        );
    }
}
