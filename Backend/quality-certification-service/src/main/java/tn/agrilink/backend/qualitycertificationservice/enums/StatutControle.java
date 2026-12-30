package tn.agrilink.backend.qualitycertificationservice.enums;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Statut d'avancement d'un controle qualite")
public enum StatutControle {
    EN_COURS,
    TERMINE,
    ANNULE
}
