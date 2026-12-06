package com.example.messagerie.service; 

import com.example.messagerie.dto.MessageResponse; 

import com.example.messagerie.entity.Message; 

import com.example.messagerie.entity.Utilisateur; 

import com.example.messagerie.repository.MessageRepository; 

import org.springframework.stereotype.Service; 

import org.springframework.transaction.annotation.Transactional; 

import java.util.List; 

@Service 

@Transactional(readOnly = true) 

public class MessageService { 

    private final MessageRepository messageRepository; 

    private final UtilisateurService utilisateurService; 

    public MessageService( 

            MessageRepository messageRepository, 

            UtilisateurService utilisateurService 

    ) { 

        this.messageRepository = messageRepository; 

        this.utilisateurService = utilisateurService; 

    } 

    public List<MessageResponse> recupererConversation(
            String usernameConnecte,
            Long interlocuteurId
    ) {
        Utilisateur utilisateurConnecte =
                utilisateurService.trouverParUsername(
                        usernameConnecte
                );

        Utilisateur interlocuteur =
                utilisateurService.trouverEntiteParId(
                        interlocuteurId
                );

        return messageRepository
                .findByExpediteurAndDestinataireOrExpediteurAndDestinataireOrderByDateEnvoiAsc(
                        utilisateurConnecte,
                        interlocuteur,
                        interlocuteur,
                        utilisateurConnecte
                )
                .stream()
                .map(this::convertirEnResponse)
                .toList();
    }
    private MessageResponse convertirEnResponse(Message message) { 

        return new MessageResponse( 

                message.getId(), 

                message.getExpediteur().getId(), 

                message.getExpediteur().getUsername(), 

                message.getDestinataire().getId(), 

                message.getDestinataire().getUsername(), 

                message.getContenu(), 

                message.getDateEnvoi(), 

                message.getStatut() 

        ); 

    } 

} 

 