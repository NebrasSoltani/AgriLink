package com.agrilink.usermanagementservice.controller;

import com.agrilink.usermanagementservice.dto.request.CreateProfileRequest;
import com.agrilink.usermanagementservice.dto.request.PublicRegisterRequest;
import com.agrilink.usermanagementservice.dto.request.UpdateProfileRequest;
import com.agrilink.usermanagementservice.dto.response.UserPublicNameResponse;
import com.agrilink.usermanagementservice.dto.response.UserResponse;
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

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/ms1/users")
@Tag(name = "User Management", description = "Inscription publique, consultation publique et gestion du profil personnel AgriLink")
public class UserController {

    private final UserService service;
    private final CurrentUser currentUser;

    public UserController(
            UserService service,
            CurrentUser currentUser
    ) {
        this.service = service;
        this.currentUser = currentUser;
    }

    // ==========================================
    // INSCRIPTION PUBLIQUE (SANS JWT PREALABLE)
    // ==========================================

    @Operation(
            summary = "Inscription publique d'un nouvel utilisateur",
            description = "Endpoint public (aucun JWT requis). Cree automatiquement le compte dans Keycloak "
                    + "avec le role choisi (CLIENT, AGRICULTEUR ou TRANSPORTEUR uniquement), puis cree le profil dans H2."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Compte Keycloak et profil H2 crees avec succes",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = UserResponse.class))),
            @ApiResponse(responseCode = "400", description = "Donnees d'inscription invalides",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Role non autorise pour l'inscription publique",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "409", description = "Username ou email deja utilise",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "502", description = "Echec de synchronisation avec Keycloak",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse register(
            @Valid @RequestBody PublicRegisterRequest request
    ) {
        return service.register(request);
    }

    @Operation(
            summary = "Recuperer le nom de famille public d'un agriculteur",
            description = "Endpoint public (aucun JWT requis) utilise par la marketplace pour afficher le nom de famille d'un agriculteur."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Nom de famille public trouve",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = UserPublicNameResponse.class))),
            @ApiResponse(responseCode = "404", description = "Agriculteur introuvable pour ce keycloakId",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
    })
    @GetMapping("/public/farmers/{keycloakId}")
    public UserPublicNameResponse getPublicFarmerName(
            @Parameter(description = "Identifiant Keycloak de l'agriculteur", required = true)
            @PathVariable String keycloakId
    ) {
        return service.getPublicFarmerName(keycloakId);
    }

    // ==========================================
    // UTILISATEUR AUTHENTIFIE
    // ==========================================

    @Operation(
            summary = "Creer le profil metier de l'utilisateur connecte",
            description = "Cree le profil local dans H2 pour un utilisateur deja authentifie dans Keycloak. "
                    + "Le role choisi doit etre CLIENT, AGRICULTEUR ou TRANSPORTEUR et correspondre au role du JWT.",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Profil cree avec succes",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = UserResponse.class))),
            @ApiResponse(responseCode = "400", description = "Donnees du profil invalides",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "401", description = "Jeton JWT absent, invalide ou expire",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Role non autorise ou absent du JWT",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "409", description = "Un profil existe deja pour ce compte",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse createMyProfile(
            @Valid @RequestBody CreateProfileRequest request
    ) {
        return service.createMyProfile(
                currentUser.keycloakId(),
                currentUser.roles(),
                request
        );
    }

    @Operation(
            summary = "Consulter mon profil utilisateur",
            description = "Retourne le profil metier complet de l'utilisateur identifie par le jeton JWT Bearer.",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Profil recupere avec succes",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = UserResponse.class))),
            @ApiResponse(responseCode = "401", description = "Jeton JWT absent, invalide ou expire",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Profil introuvable pour ce compte",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
    })
    @GetMapping("/me")
    public UserResponse getMyProfile() {

        return service.getMyProfile(
                currentUser.keycloakId()
        );
    }

    @Operation(
            summary = "Mettre a jour mon profil utilisateur",
            description = "Met a jour les informations personnelles (prenom, nom, telephone, adresse) dans Keycloak puis dans H2 "
                    + "avec mecanisme de compensation en cas d'echec local. Le role, le keycloakId et le statut ne sont jamais modifies.",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Profil mis a jour avec succes",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = UserResponse.class))),
            @ApiResponse(responseCode = "400", description = "Donnees de mise a jour invalides",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "401", description = "Jeton JWT absent, invalide ou expire",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Profil introuvable pour ce compte",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Echec de mise a jour locale apres synchronisation Keycloak",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "502", description = "Echec de synchronisation avec Keycloak",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PutMapping("/me")
    public UserResponse updateMyProfile(
            @Valid @RequestBody UpdateProfileRequest request
    ) {
        return service.updateMyProfile(
                currentUser.keycloakId(),
                request
        );
    }
}
