package tn.agrilink.backend.qualitycertificationservice.enums;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Decision issue d'un controle qualite")
public enum DecisionQualite {
    CONFORME,
    NON_CONFORME
}
