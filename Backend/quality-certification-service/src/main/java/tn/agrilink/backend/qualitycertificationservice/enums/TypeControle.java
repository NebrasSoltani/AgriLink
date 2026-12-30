package tn.agrilink.backend.qualitycertificationservice.enums;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Etape du controle qualite dans la chaine agricole")
public enum TypeControle {
    RECEPTION,
    STOCKAGE,
    AVANT_COMMERCIALISATION,
    EXPEDITION
}
