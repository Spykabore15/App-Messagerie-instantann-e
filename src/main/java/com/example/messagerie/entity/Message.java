package com.example.messagerie.entity; 

import jakarta.persistence.Column; 

import jakarta.persistence.Entity; 

import jakarta.persistence.EnumType; 

import jakarta.persistence.Enumerated; 

import jakarta.persistence.FetchType; 

import jakarta.persistence.ForeignKey; 

import jakarta.persistence.GeneratedValue; 

import jakarta.persistence.GenerationType; 

import jakarta.persistence.Id; 

import jakarta.persistence.JoinColumn; 

import jakarta.persistence.ManyToOne; 

import jakarta.persistence.PrePersist; 

import jakarta.persistence.Table; 

import java.time.LocalDateTime; 

@Entity 

@Table(name = "messages") 

public class Message { 

    @Id 

    @GeneratedValue(strategy = GenerationType.IDENTITY) 

    private Long id; 

    @ManyToOne( 

            fetch = FetchType.LAZY, 

            optional = false 

    ) 

    @JoinColumn( 

            name = "expediteur_id", 

            nullable = false, 

            foreignKey = @ForeignKey( 

                    name = "fk_message_expediteur" 

            ) 

    ) 

    private Utilisateur expediteur; 

    @ManyToOne( 

            fetch = FetchType.LAZY, 

            optional = false 

    ) 

    @JoinColumn( 

            name = "destinataire_id", 

            nullable = false, 

            foreignKey = @ForeignKey( 

                    name = "fk_message_destinataire" 

            ) 

    ) 

    private Utilisateur destinataire; 

    @Column( 

            name = "contenu", 

            nullable = false, 

            length = 2000 

    ) 

    private String contenu; 

    @Column( 

            name = "date_envoi", 

            nullable = false, 

            updatable = false 

    ) 

    private LocalDateTime dateEnvoi; 

    @Enumerated(EnumType.STRING) 

    @Column( 

            name = "statut", 

            nullable = false, 

            length = 20 

    ) 

    private StatutMessage statut; 

    public Message() { 

    } 

    public Message( 

            Utilisateur expediteur, 

            Utilisateur destinataire, 

            String contenu 

    ) { 

        this.expediteur = expediteur; 

        this.destinataire = destinataire; 

        this.contenu = contenu; 

    } 

    @PrePersist 

    public void initialiserMessage() { 

        if (dateEnvoi == null) { 

            dateEnvoi = LocalDateTime.now(); 

        } 

        if (statut == null) { 

            statut = StatutMessage.ENVOYE; 

        } 

    } 

    public Long getId() { 

        return id; 

    } 

    public Utilisateur getExpediteur() { 

        return expediteur; 

    } 

    public void setExpediteur(Utilisateur expediteur) { 

        this.expediteur = expediteur; 

    } 

    public Utilisateur getDestinataire() { 

        return destinataire; 

    } 

    public void setDestinataire(Utilisateur destinataire) { 

        this.destinataire = destinataire; 

    } 

    public String getContenu() { 

        return contenu; 

    } 

    public void setContenu(String contenu) { 

        this.contenu = contenu; 

    } 

    public LocalDateTime getDateEnvoi() { 

        return dateEnvoi; 

    } 

    public StatutMessage getStatut() { 

        return statut; 

    } 

    public void setStatut(StatutMessage statut) { 

        this.statut = statut; 

    } 

} 

 