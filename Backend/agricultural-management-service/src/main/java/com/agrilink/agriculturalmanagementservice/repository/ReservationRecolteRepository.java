package com.agrilink.agriculturalmanagementservice.repository;

import com.agrilink.agriculturalmanagementservice.entity.ReservationRecolte;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface ReservationRecolteRepository extends JpaRepository<ReservationRecolte, Long> {
    boolean existsByRecolteId(UUID recolteId);
}
