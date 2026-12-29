package com.agrilink.agriculturalmanagementservice.consumer;
import com.agrilink.agriculturalmanagementservice.config.RabbitMQConfig;
import com.agrilink.agriculturalmanagementservice.service.NotificationCertificationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;

@Service
public class CertificationConsumer {

    private static final Logger log =
            LoggerFactory.getLogger(CertificationConsumer.class);

    private final NotificationCertificationService notificationCertificationService;

    public CertificationConsumer(NotificationCertificationService notificationCertificationService) {
        this.notificationCertificationService = notificationCertificationService;
    }

    // Réception et persistance des notifications de certification via RabbitMQ.
    @RabbitListener(
            queues = RabbitMQConfig.CERTIFICATION_QUEUE,
            containerFactory = "certificationListenerFactory"
    )
    public void recevoirNotification(String message) {
        log.info("Notification de certification reçue depuis MS6 : {}", message);
        notificationCertificationService.enregistrerDepuisMessage(message);
    }
}