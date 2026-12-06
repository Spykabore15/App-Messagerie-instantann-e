package com.example.messagerie.controller; 

import com.example.messagerie.dto.UtilisateurResponse; 

import com.example.messagerie.service.UtilisateurService; 

import org.springframework.http.ResponseEntity; 

import org.springframework.web.bind.annotation.GetMapping; 

import org.springframework.web.bind.annotation.RequestMapping; 

import org.springframework.web.bind.annotation.RestController; 

import java.util.List; 

@RestController 

@RequestMapping("/api/utilisateurs") 

public class UtilisateurController { 

    private final UtilisateurService utilisateurService; 

    public UtilisateurController( 

            UtilisateurService utilisateurService 

    ) { 

        this.utilisateurService = utilisateurService; 

    } 

    @GetMapping 

    public ResponseEntity<List<UtilisateurResponse>> 

    listerUtilisateurs() { 

        return ResponseEntity.ok( 

                utilisateurService.listerUtilisateurs() 

        ); 

    } 

} 

 