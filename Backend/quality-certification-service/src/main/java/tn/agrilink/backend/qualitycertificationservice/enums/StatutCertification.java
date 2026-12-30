package tn.agrilink.backend.qualitycertificationservice.enums;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Statut du cycle de vie d'une certification")
public enum StatutCertification {
    VALIDEE,
    EXPIREE,
    ARCHIVEE
}
