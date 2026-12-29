package com.agrilink.agriculturalmanagementservice.securite;

import com.agrilink.agriculturalmanagementservice.dto.UserMS1ResponseDTO;
import com.agrilink.agriculturalmanagementservice.dto.UtilisateurDTO;
import com.agrilink.agriculturalmanagementservice.openfeign.UserManagementClient;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.UUID;

/**
 * Filtre HTTP interceptant le token JWT et récupérant les informations de l'utilisateur
 * via un appel synchrone à MS1 (User Management Service) pour initialiser le contexte
 * de sécurité local.
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class FiltreSecurite extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(FiltreSecurite.class);

    private final UserManagementClient userManagementClient;

    public FiltreSecurite(UserManagementClient userManagementClient) {
        this.userManagementClient = userManagementClient;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        try {
            String authHeader = request.getHeader("Authorization");
            if (authHeader != null && !authHeader.isBlank()) {
                try {
                    UserMS1ResponseDTO user = userManagementClient.getConnectedUser(authHeader);
                    if (user != null && user.keycloakId() != null) {
                        UUID userId = UUID.fromString(user.keycloakId());
                        String role = user.userRole();
                        UtilisateurDTO utilisateur = new UtilisateurDTO(userId, role);
                        ContexteSecurite.definirUtilisateurConnecte(utilisateur);
                        log.debug("Utilisateur connecté : {} avec rôle {}", userId, role);
                    }
                } catch (Exception e) {
                    log.error("Erreur lors de l'appel à MS1 pour récupérer l'utilisateur : {}", e.getMessage(), e);
                }
            }

            filterChain.doFilter(request, response);
        } finally {
            ContexteSecurite.reinitialiser();
        }
    }
}
