package com.example.messagerie.controller; 

import com.example.messagerie.dto.CompteCreationRequest; 

import com.example.messagerie.dto.LoginRequest; 

import com.example.messagerie.dto.LoginResponse; 

import com.example.messagerie.dto.UtilisateurResponse; 

import com.example.messagerie.service.AuthService; 

import com.example.messagerie.service.UtilisateurService; 

import jakarta.validation.Valid; 

import org.springframework.http.HttpStatus; 

import org.springframework.http.ResponseEntity; 

import org.springframework.web.bind.annotation.PostMapping; 

import org.springframework.web.bind.annotation.RequestBody; 

import org.springframework.web.bind.annotation.RequestMapping; 

import org.springframework.web.bind.annotation.RestController; 

@RestController 

@RequestMapping("/api") 

public class AuthController { 

    private final UtilisateurService utilisateurService; 

    private final AuthService authService; 

    public AuthController( 

            UtilisateurService utilisateurService, 

            AuthService authService 

    ) { 

        this.utilisateurService = utilisateurService; 

        this.authService = authService; 

    } 

    @PostMapping("/comptes") 

    public ResponseEntity<UtilisateurResponse> creerCompte( 

            @Valid @RequestBody CompteCreationRequest request 

    ) { 

        UtilisateurResponse utilisateur = 

                utilisateurService.creerCompte(request); 

        return ResponseEntity 

                .status(HttpStatus.CREATED) 

                .body(utilisateur); 

    } 

    @PostMapping("/auth/login") 

    public ResponseEntity<LoginResponse> connecter( 

            @Valid @RequestBody LoginRequest request 

    ) { 

        return ResponseEntity.ok( 

                authService.connecter(request) 

        ); 

    } 

} 

 