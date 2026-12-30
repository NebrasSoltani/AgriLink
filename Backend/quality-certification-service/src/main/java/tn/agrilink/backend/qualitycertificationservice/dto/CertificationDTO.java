package tn.agrilink.backend.qualitycertificationservice.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import tn.agrilink.backend.qualitycertificationservice.enums.StatutCertification;
import java.time.LocalDate;
import java.util.UUID;

@Schema(description = "Donnees d'une certification agricole")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CertificationDTO {

    @Schema(description = "Identifiant unique de la certification", example = "1")
    private Long idCertification;
    @Schema(description = "Nom de la certification", example = "Bio Tunisie")
    private String nomCertification;
    @Schema(description = "Numero officiel de la certification", example = "CERT-2026-001")
    private String numeroCertification;
    @Schema(description = "Date de delivrance", example = "2026-01-15")
    private LocalDate dateDelivrance;
    @Schema(description = "Date d'expiration", example = "2027-01-15")
    private LocalDate dateExpiration;
    @Schema(description = "Statut de la certification", example = "VALIDEE")
    private StatutCertification statut;
    @Schema(description = "Chemin ou reference interne du document certificat")
    private String documentCertificat;
    @Schema(description = "Nom original du fichier televerse", example = "certificat-bio.pdf")
    private String documentNomOriginal;
    @Schema(description = "Type MIME du document", example = "application/pdf")
    private String documentTypeMime;
    @Schema(description = "Taille du document en octets", example = "245120")
    private Long documentTailleOctets;
    @Schema(description = "Indique si un document justificatif est televerse", example = "true")
    private boolean documentTeleverse;
    @Schema(description = "Identifiant UUID de la recolte associee (MS2)")
    private UUID recolteId;
    @Schema(description = "Identifiant interne du responsable qualite", example = "3")
    private Long idResponsable;
}
