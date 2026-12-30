package com.agrilink.usermanagementservice.controller;

import com.agrilink.usermanagementservice.dto.request.AdminCreateUserRequest;
import com.agrilink.usermanagementservice.dto.response.PageResponse;
import com.agrilink.usermanagementservice.dto.response.UserResponse;
import com.agrilink.usermanagementservice.dto.response.UserStatisticsResponse;
import com.agrilink.usermanagementservice.enumeration.UserRole;
import com.agrilink.usermanagementservice.exception.ErrorResponse;
import com.agrilink.usermanagementservice.security.CurrentUser;
import com.agrilink.usermanagementservice.service.UserService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;

import jakarta.validation.Valid;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/ms1/users")
@Tag(name = "Admin User Management", description = "Administration des utilisateurs AgriLink (role ADMIN requis)")
public class AdminUserController {

    private final UserService service;
    private final CurrentUser currentUser;

    public AdminUserController(
            UserService service,
            CurrentUser currentUser
    ) {
        this.service = service;
        this.currentUser = currentUser;
    }

    // Creer un responsable
    @Operation(
            summary = "Creer un compte responsable",
            description = "Cree un utilisateur dans Keycloak et H2 avec le role RESPONSABLE_COOPERATIVE ou RESPONSABLE_QUALITE uniquement. "
                    + "Necessite le role ADMIN.",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Responsable cree avec succes",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = UserResponse.class))),
            @ApiResponse(responseCode = "400", description = "Donnees de creation invalides",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "401", description = "Jeton JWT absent, invalide ou expire",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Role ADMIN requis ou role cible non autorise",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "409", description = "Username ou email deja utilise",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "502", description = "Echec de synchronisation avec Keycloak",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PostMapping("/admin/create")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    public UserResponse createManagedUser(
            @Valid @RequestBody AdminCreateUserRequest request
    ) {
        return service.createManagedUser(request);
    }

    // Lister et rechercher les utilisateurs
    @Operation(
            summary = "Lister et rechercher les utilisateurs",
            description = "Retourne une liste paginee des utilisateurs tries par nom de famille, "
                    + "avec filtrage optionnel par nom/prenom et par role. Necessite le role ADMIN.",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Page d'utilisateurs recuperee avec succes"),
            @ApiResponse(responseCode = "400", description = "Parametres de requete invalides (ex. role inconnu)",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "401", description = "Jeton JWT absent, invalide ou expire",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Role ADMIN requis",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
    })
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public PageResponse<UserResponse> list(
            @Parameter(description = "Terme de recherche (prenom ou nom, insensible a la casse)")
            @RequestParam(required = false) String name,
            @Parameter(description = "Filtre par role metier")
            @RequestParam(required = false) UserRole role,
            @Parameter(description = "Index de la page (base 0)", example = "0")
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Nombre d'elements par page (1 a 100)", example = "20")
            @RequestParam(defaultValue = "20") int size
    ) {

        int safePage = Math.max(page, 0);
        int safeSize = Math.min(Math.max(size, 1), 100);

        return PageResponse.from(
                service.search(
                        name,
                        role,
                        PageRequest.of(
                                safePage,
                                safeSize,
                                Sort.by("lastName").ascending()
                        )
                )
        );
    }

    // Statistiques
    @Operation(
            summary = "Consulter les statistiques des utilisateurs",
            description = "Retourne le nombre total d'utilisateurs et leur repartition par role. Necessite le role ADMIN.",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Statistiques calculees avec succes",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = UserStatisticsResponse.class))),
            @ApiResponse(responseCode = "401", description = "Jeton JWT absent, invalide ou expire",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Role ADMIN requis",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
    })
    @GetMapping("/statistics")
    @PreAuthorize("hasRole('ADMIN')")
    public UserStatisticsResponse statistics() {

        return service.statistics();
    }

    // Consulter un utilisateur
    @Operation(
            summary = "Consulter un utilisateur par son identifiant interne",
            description = "Retourne le profil complet d'un utilisateur identifie par son ID interne H2. Necessite le role ADMIN.",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Utilisateur trouve",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = UserResponse.class))),
            @ApiResponse(responseCode = "400", description = "Identifiant invalide",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "401", description = "Jeton JWT absent, invalide ou expire",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Role ADMIN requis",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Utilisateur introuvable",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
    })
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public UserResponse getById(
            @Parameter(description = "Identifiant interne (H2) de l'utilisateur", required = true)
            @PathVariable Long id
    ) {
        return service.getById(id);
    }

    // Supprimer un utilisateur
    @Operation(
            summary = "Supprimer un utilisateur",
            description = "Supprime le compte dans Keycloak puis le profil dans H2. "
                    + "Un administrateur ne peut pas supprimer son propre compte. Necessite le role ADMIN.",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Utilisateur supprime avec succes"),
            @ApiResponse(responseCode = "400", description = "Tentative de suppression de son propre compte",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "401", description = "Jeton JWT absent, invalide ou expire",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Role ADMIN requis",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Utilisateur introuvable",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "502", description = "Echec de synchronisation avec Keycloak",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
    })
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMIN')")
    public void deleteUser(
            @Parameter(description = "Identifiant interne (H2) de l'utilisateur", required = true)
            @PathVariable Long id
    ) {
        service.deleteUser(
                id,
                currentUser.keycloakId()
        );
    }

    // Activer un utilisateur
    @Operation(
            summary = "Activer un profil utilisateur",
            description = "Active le profil utilisateur dans H2 et le compte correspondant dans Keycloak. "
                    + "Publie un evenement RabbitMQ si le role est AGRICULTEUR. "
                    + "Retourne une erreur 400 si le profil est deja actif ou s'il s'agit du compte ADMIN courant. "
                    + "Necessite le role ADMIN.",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Profil active avec succes",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = UserResponse.class))),
            @ApiResponse(responseCode = "400", description = "Profil deja actif ou operation invalide",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "401", description = "Jeton JWT absent, invalide ou expire",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Role ADMIN requis",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Utilisateur introuvable",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Echec de mise a jour locale apres activation Keycloak",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "502", description = "Echec de synchronisation avec Keycloak",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PatchMapping("/{id}/activate")
    @PreAuthorize("hasRole('ADMIN')")
    public UserResponse activateUser(
            @Parameter(description = "Identifiant interne (H2) de l'utilisateur", required = true)
            @PathVariable Long id
    ) {
        return service.activateUser(id, currentUser.keycloakId());
    }

    // Desactiver un utilisateur
    @Operation(
            summary = "Desactiver un profil utilisateur",
            description = "Desactive le profil utilisateur dans H2 et le compte correspondant dans Keycloak. "
                    + "Publie un evenement RabbitMQ si le role est AGRICULTEUR. "
                    + "Retourne une erreur 400 si le profil est deja inactif ou s'il s'agit du compte ADMIN courant. "
                    + "Necessite le role ADMIN.",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Profil desactive avec succes",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = UserResponse.class))),
            @ApiResponse(responseCode = "400", description = "Profil deja inactif ou operation invalide",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "401", description = "Jeton JWT absent, invalide ou expire",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Role ADMIN requis",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Utilisateur introuvable",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Echec de mise a jour locale apres desactivation Keycloak",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "502", description = "Echec de synchronisation avec Keycloak",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PatchMapping("/{id}/deactivate")
    @PreAuthorize("hasRole('ADMIN')")
    public UserResponse deactivateUser(
            @Parameter(description = "Identifiant interne (H2) de l'utilisateur", required = true)
            @PathVariable Long id
    ) {
        return service.deactivateUser(id, currentUser.keycloakId());
    }
}
