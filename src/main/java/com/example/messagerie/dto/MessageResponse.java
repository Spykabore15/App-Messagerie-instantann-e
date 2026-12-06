package com.example.messagerie.dto; 

import com.example.messagerie.entity.StatutMessage; 

import java.time.LocalDateTime; 

public record MessageResponse( 

        Long id, 

        Long expediteurId, 

        String expediteurUsername, 

        Long destinataireId, 

        String destinataireUsername, 

        String contenu, 

        LocalDateTime dateEnvoi, 

        StatutMessage statut 

) { 

} 

 