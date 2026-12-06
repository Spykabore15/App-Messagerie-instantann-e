package com.example.messagerie.entity; 

import jakarta.persistence.Column; 

import jakarta.persistence.Entity; 

import jakarta.persistence.GeneratedValue; 

import jakarta.persistence.GenerationType; 

import jakarta.persistence.Id; 

import jakarta.persistence.PrePersist; 

import jakarta.persistence.Table; 

import java.time.LocalDateTime; 

@Entity 

@Table(name = "utilisateurs") 

public class Utilisateur { 

    @Id 

    @GeneratedValue(strategy = GenerationType.IDENTITY) 

    private Long id; 

    @Column( 

            name = "username", 

            nullable = false, 

            unique = true, 

            length = 50 

    ) 

    private String username; 

    @Column( 

            name = "mot_de_passe", 

            nullable = false 

    ) 

    private String motDePasse; 

    @Column( 

            name = "date_creation", 

            nullable = false, 

            updatable = false 

    ) 

    private LocalDateTime dateCreation; 

    public Utilisateur() { 

    } 

    public Utilisateur(String username, String motDePasse) { 

        this.username = username; 

        this.motDePasse = motDePasse; 

    } 

    @PrePersist 

    public void definirDateCreation() { 

        if (dateCreation == null) { 

            dateCreation = LocalDateTime.now(); 

        } 

    } 

    public Long getId() { 

        return id; 

    } 

    public String getUsername() { 

        return username; 

    } 

    public void setUsername(String username) { 

        this.username = username; 

    } 

    public String getMotDePasse() { 

        return motDePasse; 

    } 

    public void setMotDePasse(String motDePasse) { 

        this.motDePasse = motDePasse; 

    } 

    public LocalDateTime getDateCreation() { 

        return dateCreation; 

    } 

} 

 