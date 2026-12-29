package com.agrilink.agriculturalmanagementservice.repository;

import com.agrilink.agriculturalmanagementservice.entity.NotificationCertification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface NotificationCertificationRepository extends JpaRepository<NotificationCertification, UUID> {

    List<NotificationCertification> findByAgriculteurIdOrderByRecueLeDesc(UUID agriculteurId);

    List<NotificationCertification> findAllByOrderByRecueLeDesc();
}
