package com.example.messagerie.service;

import com.example.messagerie.dto.LoginRequest;
import com.example.messagerie.dto.LoginResponse;
import com.example.messagerie.entity.Utilisateur;
import com.example.messagerie.exception.IdentifiantsInvalidesException;
import com.example.messagerie.repository.UtilisateurRepository;
import com.example.messagerie.security.JwtService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final UtilisateurRepository utilisateurRepository;
    private final JwtService jwtService;

    public AuthService(
            AuthenticationManager authenticationManager,
            UtilisateurRepository utilisateurRepository,
            JwtService jwtService
    ) {
        this.authenticationManager = authenticationManager;
        this.utilisateurRepository = utilisateurRepository;
        this.jwtService = jwtService;
    }

    public LoginResponse connecter(LoginRequest request) {
        String username = request.username().trim();

        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            username,
                            request.motDePasse()
                    )
            );
        } catch (
                BadCredentialsException
                | org.springframework.security.authentication
                    .InternalAuthenticationServiceException exception
        ) {
            throw new IdentifiantsInvalidesException(
                    "Nom d'utilisateur ou mot de passe incorrect"
            );
        
        }

        Utilisateur utilisateur = utilisateurRepository
                .findByUsernameIgnoreCase(username)
                .orElseThrow(() ->
                        new IdentifiantsInvalidesException(
                                "Nom d'utilisateur ou mot de passe incorrect"
                        )
                );

        String token = jwtService.genererToken(utilisateur);

        return new LoginResponse(
                utilisateur.getId(),
                utilisateur.getUsername(),
                token,
                "Bearer",
                jwtService.getExpirationMs()
        );
    }
}