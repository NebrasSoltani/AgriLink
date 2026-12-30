package tn.agrilink.backend.qualitycertificationservice.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.time.LocalDate;
import java.util.UUID;

@Schema(description = "Recolte recuperee depuis MS2 (agricultural-management-service) via OpenFeign")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class RecolteRemoteDTO {

    @Schema(description = "Identifiant UUID de la recolte")
    private UUID id;
    @Schema(description = "Identifiant UUID du produit agricole")
    private UUID produitId;
    @Schema(description = "Identifiant UUID de l'agriculteur")
    private UUID agriculteurId;
    @Schema(description = "Quantite totale recoltee", example = "500.0")
    private Double quantiteTotale;
    @Schema(description = "Quantite encore disponible", example = "350.0")
    private Double quantiteDisponible;
    @Schema(description = "Date de recolte", example = "2026-12-01")
    private LocalDate dateRecolte;
    @Schema(description = "Date de disponibilite", example = "2026-12-05")
    private LocalDate dateDisponibilite;
    @Schema(description = "Description de la recolte")
    private String description;
    @Schema(description = "Statut de la recolte cote MS2")
    private String statut;
    // Métadonnées calculées par MS6 et ignorées lors de la désérialisation depuis MS2.
    @Schema(description = "Indique si des mesures correctives sont requises suite a une non-conformite")
    private boolean mesuresCorrectivesRequises;
    @Schema(description = "Motif de la derniere non-conformite constatee")
    private String motifDerniereNonConformite;

    public RecolteRemoteDTO(UUID id, UUID produitId, UUID agriculteurId,
                            Double quantiteTotale, Double quantiteDisponible,
                            LocalDate dateRecolte, LocalDate dateDisponibilite,
                            String description, String statut) {
        this.id = id;
        this.produitId = produitId;
        this.agriculteurId = agriculteurId;
        this.quantiteTotale = quantiteTotale;
        this.quantiteDisponible = quantiteDisponible;
        this.dateRecolte = dateRecolte;
        this.dateDisponibilite = dateDisponibilite;
        this.description = description;
        this.statut = statut;
    }
}
