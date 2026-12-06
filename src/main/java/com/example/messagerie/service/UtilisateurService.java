package com.example.messagerie.service; 

import com.example.messagerie.dto.CompteCreationRequest; 


import com.example.messagerie.dto.UtilisateurResponse; 

import com.example.messagerie.entity.Utilisateur; 

import com.example.messagerie.exception.RessourceIntrouvableException; 

import com.example.messagerie.exception.UsernameDejaUtiliseException; 

import com.example.messagerie.repository.UtilisateurRepository; 

import org.springframework.security.crypto.password.PasswordEncoder; 

import org.springframework.stereotype.Service; 

import org.springframework.transaction.annotation.Transactional; 

import java.util.List;

import com.example.messagerie.websocket.WebSocketSessionRegistry;

@Service 

@Transactional 

public class UtilisateurService { 

    private final UtilisateurRepository utilisateurRepository; 

    private final PasswordEncoder passwordEncoder; 
    private final WebSocketSessionRegistry sessionRegistry;
    public UtilisateurService( 

            UtilisateurRepository utilisateurRepository, 

            PasswordEncoder passwordEncoder,
            WebSocketSessionRegistry sessionRegistry

    ) { 

        this.utilisateurRepository = utilisateurRepository; 

        this.passwordEncoder = passwordEncoder; 
        this.sessionRegistry = sessionRegistry;

    } 

    public UtilisateurResponse creerCompte( 

            CompteCreationRequest request 

    ) { 

        String usernameNormalise = request.username().trim(); 

        if (utilisateurRepository.existsByUsernameIgnoreCase(usernameNormalise)) { 

            throw new UsernameDejaUtiliseException( 

                    "Le nom d'utilisateur est déjà utilisé" 

            ); 

        } 

        String motDePasseHache = 

                passwordEncoder.encode(request.motDePasse()); 

        Utilisateur utilisateur = new Utilisateur( 

                usernameNormalise, 

                motDePasseHache 

        ); 

        Utilisateur utilisateurEnregistre = 

                utilisateurRepository.save(utilisateur); 

        return convertirEnResponse(utilisateurEnregistre); 

    } 

    @Transactional(readOnly = true)
    public List<UtilisateurResponse> listerUtilisateurs() {
        return utilisateurRepository
                .findAllByOrderByUsernameAsc()
                .stream()
                .map(this::convertirEnResponse)
                .toList();
    }

    @Transactional(readOnly = true) 

    public Utilisateur trouverEntiteParId(Long id) { 

        return utilisateurRepository.findById(id) 

                .orElseThrow(() -> 

                        new RessourceIntrouvableException( 

                                "Utilisateur introuvable : " + id 

                        ) 

                ); 

    }
    
    @Transactional(readOnly = true)
    public Utilisateur trouverParUsername(String username) {
        return utilisateurRepository
                .findByUsernameIgnoreCase(username)
                .orElseThrow(() ->
                        new RessourceIntrouvableException(
                                "Utilisateur connecté introuvable"
                        )
                );
    }

    private UtilisateurResponse convertirEnResponse(
            Utilisateur utilisateur
    ) {
        return new UtilisateurResponse(
                utilisateur.getId(),
                utilisateur.getUsername(),
                utilisateur.getDateCreation(),
                sessionRegistry.estConnecte(
                        utilisateur.getId()
                )
        );
    }

} 

 