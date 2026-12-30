package tn.agrilink.backend.qualitycertificationservice.enums;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Type de rapport PDF genere")
public enum TypeRapport {
    CONTROLE_QUALITE,
    CERTIFICATION
}
