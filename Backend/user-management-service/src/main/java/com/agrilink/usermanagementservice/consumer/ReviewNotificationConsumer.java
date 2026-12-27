package com.agrilink.usermanagementservice.consumer;

import com.agrilink.usermanagementservice.service.NotificationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class ReviewNotificationConsumer {

    private static final Logger logger = LoggerFactory.getLogger(ReviewNotificationConsumer.class);

    @Autowired
    private NotificationService notificationService;

    @RabbitListener(queues = "ms7.farmer.review.notifications")
    public void handleReviewCreated(ReviewCreatedEvent event) {
        try {
            logger.info("Nouvel avis reçu pour agriculteur {} : note {}/5", 
                event.getAgriculteurId(), event.getNote());
            
            // Notifier l'agriculteur
            notificationService.notifyFarmerOfNewReview(
                event.getAgriculteurId(),
                event.getReviewId(),
                event.getCommandeId(),
                event.getClientId(),
                event.getNote(),
                event.getCommentaire()
            );
            
            logger.info("Notification envoyée à l'agriculteur {}", event.getAgriculteurId());
        } catch (Exception e) {
            logger.error("Erreur lors du traitement de l'événement d'avis : {}", e.getMessage(), e);
        }
    }
}
