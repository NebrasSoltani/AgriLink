package tn.agrilink.backend.qualitycertificationservice.controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.CacheControl;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.bind.annotation.*;
import tn.agrilink.backend.qualitycertificationservice.dto.ApiErrorResponse;
import tn.agrilink.backend.qualitycertificationservice.dto.CertificationDTO;
import tn.agrilink.backend.qualitycertificationservice.dto.ChangerStatutCertificationDTO;
import tn.agrilink.backend.qualitycertificationservice.dto.RecolteRemoteDTO;
import tn.agrilink.backend.qualitycertificationservice.services.ICertificationService;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

@RestController
@RequestMapping("/api/qualite-agricole/certifications")
@AllArgsConstructor
@Tag(name = "Certifications", description = "Gestion des certifications agricoles et de leurs documents justificatifs")
@SecurityRequirement(name = "bearerAuth")
public class CertificationController {

    private final ICertificationService service;

    // Créer une certification
    @Operation(
            summary = "Creer une certification",
            description = "Cree une certification agricole associee a une recolte avec document justificatif optionnel (multipart/form-data)."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Certification creee avec succes",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = CertificationDTO.class))),
            @ApiResponse(responseCode = "400", description = "Donnees ou fichier invalides",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "401", description = "Jeton JWT absent, invalide ou expire",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Acces refuse",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "409", description = "Conflit / numero de certification deja existant",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "413", description = "Document depassant la taille maximale autorisee",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "503", description = "Microservice distant (MS1/MS2) indisponible",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public CertificationDTO add(
            @ModelAttribute CertificationDTO dto,
            @Parameter(description = "Document justificatif (PDF ou image, optionnel)")
            @RequestPart(value = "document", required = false) MultipartFile document) {
        return service.add(dto, document);
    }

    // Consulter toutes les certifications
    @Operation(summary = "Lister toutes les certifications")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Liste des certifications recuperee"),
            @ApiResponse(responseCode = "401", description = "Jeton JWT absent, invalide ou expire",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Acces refuse",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    @GetMapping
    public List<CertificationDTO> retrieveAll() {
        return service.retrieveAll();
    }

    // Toutes les récoltes de MS2, sans les règles d'éligibilité propres aux contrôles qualité.
    @Operation(
            summary = "Lister les recoltes disponibles pour certification",
            description = "Recupere toutes les recoltes depuis MS2 via OpenFeign sans appliquer les regles d'eligibilite des controles qualite."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Liste des recoltes recuperee"),
            @ApiResponse(responseCode = "401", description = "Jeton JWT absent, invalide ou expire",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Acces refuse",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "503", description = "Service MS2 indisponible",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    @GetMapping("/recoltes-disponibles")
    public List<RecolteRemoteDTO> getRecoltesPourCertification() {
        return service.getRecoltesPourCertification();
    }

    // Consulter une certification par ID
    @Operation(summary = "Consulter une certification par ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Certification trouvee",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = CertificationDTO.class))),
            @ApiResponse(responseCode = "401", description = "Jeton JWT absent, invalide ou expire",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Acces refuse",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Certification introuvable",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    @GetMapping("/{id}")
    public CertificationDTO retrieve(
            @Parameter(description = "Identifiant de la certification", required = true)
            @PathVariable Long id) {
        return service.retrieve(id);
    }

    // Modifier une certification
    @Operation(
            summary = "Modifier une certification",
            description = "Met a jour les informations d'une certification et permet de remplacer son document justificatif (multipart/form-data)."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Certification mise a jour",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = CertificationDTO.class))),
            @ApiResponse(responseCode = "400", description = "Donnees ou fichier invalides",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "401", description = "Jeton JWT absent, invalide ou expire",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Acces refuse",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Certification introuvable",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "413", description = "Document depassant la taille maximale autorisee",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    @PutMapping(value = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public CertificationDTO update(
            @Parameter(description = "Identifiant de la certification", required = true)
            @PathVariable Long id,
            @ModelAttribute CertificationDTO dto,
            @Parameter(description = "Nouveau document justificatif (optionnel)")
            @RequestPart(value = "document", required = false) MultipartFile document) {
        return service.update(id, dto, document);
    }

    @Operation(summary = "Consulter le document justificatif (inline)")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Flux binaire du document justificatif"),
            @ApiResponse(responseCode = "401", description = "Jeton JWT absent, invalide ou expire",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Acces refuse",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Certification ou document introuvable",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    @GetMapping("/{id}/document")
    public ResponseEntity<Resource> consulterDocument(
            @Parameter(description = "Identifiant de la certification", required = true)
            @PathVariable Long id) {
        return documentResponse(id, false);
    }

    @Operation(summary = "Telecharger le document justificatif (attachment)")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Fichier justificatif en piece jointe"),
            @ApiResponse(responseCode = "401", description = "Jeton JWT absent, invalide ou expire",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Acces refuse",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Certification ou document introuvable",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    @GetMapping("/{id}/document/telecharger")
    public ResponseEntity<Resource> telechargerDocument(
            @Parameter(description = "Identifiant de la certification", required = true)
            @PathVariable Long id) {
        return documentResponse(id, true);
    }

    private ResponseEntity<Resource> documentResponse(Long id, boolean download) {
        var document = service.getDocument(id, download);
        ContentDisposition disposition = (download
                ? ContentDisposition.attachment()
                : ContentDisposition.inline())
                .filename(document.originalName(), StandardCharsets.UTF_8)
                .build();
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(document.contentType()))
                .contentLength(document.size())
                .header(HttpHeaders.CONTENT_DISPOSITION, disposition.toString())
                .header("X-Content-Type-Options", "nosniff")
                .cacheControl(CacheControl.noStore().cachePrivate().mustRevalidate().maxAge(Duration.ZERO))
                .body(document.resource());
    }

    // Modifier le statut d'une certification
    @Operation(summary = "Changer le statut d'une certification")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Statut modifie avec succes",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = CertificationDTO.class))),
            @ApiResponse(responseCode = "400", description = "Transition de statut invalide",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "401", description = "Jeton JWT absent, invalide ou expire",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Acces refuse",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Certification introuvable",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    @PatchMapping("/{id}/statut")
    public CertificationDTO changerStatut(
            @Parameter(description = "Identifiant de la certification", required = true)
            @PathVariable Long id,
            @RequestBody ChangerStatutCertificationDTO dto) {
        return service.changerStatut(id, dto.getStatut());
    }

    // Archiver une certification
    @Operation(summary = "Archiver une certification")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Certification archivee avec succes"),
            @ApiResponse(responseCode = "400", description = "Archivage impossible",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "401", description = "Jeton JWT absent, invalide ou expire",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Acces refuse",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Certification introuvable",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    @PatchMapping("/{id}/archivage")
    public Map<String, String> archive(
            @Parameter(description = "Identifiant de la certification", required = true)
            @PathVariable Long id) {

        service.archive(id);

        return Map.of(
                "message",
                "La certification a été archivée avec succès."
        );
    }

    // Rechercher les certifications par nom
    @Operation(summary = "Rechercher des certifications par nom")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Resultats de recherche retournes"),
            @ApiResponse(responseCode = "400", description = "Parametre 'nom' manquant",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "401", description = "Jeton JWT absent, invalide ou expire",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Acces refuse",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    @GetMapping("/recherche")
    public List<CertificationDTO> rechercherParNom(
            @Parameter(description = "Nom ou fragment du nom de certification", required = true)
            @RequestParam String nom) {
        return service.rechercherParNom(nom);
    }

    // Consulter les certifications associées à une récolte
    @Operation(summary = "Lister les certifications d'une recolte")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Certifications associees a la recolte"),
            @ApiResponse(responseCode = "400", description = "UUID de recolte invalide",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "401", description = "Jeton JWT absent, invalide ou expire",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Acces refuse",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    @GetMapping("/recolte/{recolteId}")
    public List<CertificationDTO> rechercherParRecolte(
            @Parameter(description = "Identifiant UUID de la recolte", required = true)
            @PathVariable UUID recolteId) {
        return service.rechercherParRecolte(recolteId);
    }
}
