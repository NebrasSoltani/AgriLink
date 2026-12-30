package tn.agrilink.backend.qualitycertificationservice.controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import tn.agrilink.backend.qualitycertificationservice.services.SuiviRecolteQualiteService;

import java.util.Set;
import java.util.UUID;

@RestController
@RequestMapping("/api/qualite-agricole/public")
@AllArgsConstructor
@Tag(name = "Public Quality", description = "Endpoints publics de consultation qualite pour la marketplace (aucun JWT requis)")
@SecurityRequirements
public class PublicQualityController {

    private final SuiviRecolteQualiteService suiviRecolteQualiteService;

    @Operation(
            summary = "Lister les identifiants des produits controles",
            description = "Endpoint public (aucun jeton JWT requis) retournant l'ensemble des UUID de produits ayant un controle qualite valide."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Ensemble des UUID de produits controles")
    })
    @GetMapping("/produits-controles")
    public Set<UUID> listerProduitsControles() {
        return suiviRecolteQualiteService.listerProduitsControles();
    }

    @Operation(
            summary = "Lister les offres controlees",
            description = "Endpoint public (aucun jeton JWT requis) retournant l'ensemble des identifiants d'offres ayant une qualite validee."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Ensemble des identifiants d'offres controlees")
    })
    @GetMapping("/offres-controlees")
    public Set<String> listerOffresControlees() {
        return suiviRecolteQualiteService.listerOffresControlees();
    }
}
