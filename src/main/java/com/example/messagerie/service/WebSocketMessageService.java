package com.example.messagerie.service;

import com.example.messagerie.dto.websocket.MessageWebSocketResult;
import com.example.messagerie.dto.websocket.WebSocketEventType;
import com.example.messagerie.dto.websocket.WebSocketMessageRequest;
import com.example.messagerie.dto.websocket.WebSocketMessageResponse;
import com.example.messagerie.entity.Message;
import com.example.messagerie.entity.StatutMessage;
import com.example.messagerie.entity.Utilisateur;
import com.example.messagerie.exception.MessageWebSocketInvalideException;
import com.example.messagerie.repository.MessageRepository;
import com.example.messagerie.repository.UtilisateurRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.example.messagerie.dto.websocket.MessageLuResult;
import com.example.messagerie.dto.websocket.WebSocketMessageLuRequest;
import com.example.messagerie.dto.websocket.WebSocketMessageLuResponse;

import java.time.LocalDateTime;
import java.util.List;
@Service
public class WebSocketMessageService {

    private static final int TAILLE_MAXIMALE_MESSAGE =
            2000;

    private final UtilisateurRepository utilisateurRepository;
    private final MessageRepository messageRepository;

    public WebSocketMessageService(
            UtilisateurRepository utilisateurRepository,
            MessageRepository messageRepository
    ) {
        this.utilisateurRepository =
                utilisateurRepository;

        this.messageRepository =
                messageRepository;
    }

    @Transactional
    public MessageWebSocketResult enregistrerMessage(
            Long expediteurId,
            WebSocketMessageRequest request
    ) {
        validerRequete(request);

        Utilisateur expediteur =
                utilisateurRepository
                        .findById(expediteurId)
                        .orElseThrow(() ->
                                new MessageWebSocketInvalideException(
                                        "EXPEDITEUR_INTROUVABLE",
                                        "L'utilisateur connecté n'existe plus"
                                )
                        );

        Utilisateur destinataire =
                utilisateurRepository
                        .findById(request.destinataireId())
                        .orElseThrow(() ->
                                new MessageWebSocketInvalideException(
                                        "DESTINATAIRE_INTROUVABLE",
                                        "Le destinataire demandé n'existe pas"
                                )
                        );

        String contenuNormalise =
                request.contenu().trim();

        Message message = new Message(
                expediteur,
                destinataire,
                contenuNormalise
        );

        message.setStatut(StatutMessage.ENVOYE);

        Message messageEnregistre =
                messageRepository.saveAndFlush(message);

        WebSocketMessageResponse response =
                convertirEnResponse(
                        messageEnregistre,
                        WebSocketEventType.MESSAGE
                );

        return new MessageWebSocketResult(
                messageEnregistre,
                response
        );
    }

    @Transactional
    public WebSocketMessageResponse marquerLivre(
            Long messageId,
            WebSocketEventType type
    ) {
        Message message = messageRepository
                .findById(messageId)
                .orElseThrow(() ->
                        new MessageWebSocketInvalideException(
                                "MESSAGE_INTROUVABLE",
                                "Le message enregistré est introuvable"
                        )
                );

        message.setStatut(StatutMessage.LIVRE);

        Message messageMisAJour =
                messageRepository.saveAndFlush(message);

        return convertirEnResponse(
                messageMisAJour,
                type
        );
    }

    public WebSocketMessageResponse creerConfirmation(
            WebSocketMessageResponse response,
            StatutMessage statut
    ) {
        return new WebSocketMessageResponse(
                WebSocketEventType.MESSAGE_ENVOYE,
                response.messageId(),
                response.expediteurId(),
                response.expediteurUsername(),
                response.destinataireId(),
                response.destinataireUsername(),
                response.contenu(),
                response.dateEnvoi(),
                statut
        );
    }

    private void validerRequete(
            WebSocketMessageRequest request
    ) {
        if (request == null) {
            throw new MessageWebSocketInvalideException(
                    "REQUETE_INVALIDE",
                    "Le message JSON est obligatoire"
            );
        }

        if (request.type() != WebSocketEventType.MESSAGE) {
            throw new MessageWebSocketInvalideException(
                    "TYPE_INVALIDE",
                    "Le type d'événement doit être MESSAGE"
            );
        }

        if (request.destinataireId() == null) {
            throw new MessageWebSocketInvalideException(
                    "DESTINATAIRE_OBLIGATOIRE",
                    "L'identifiant du destinataire est obligatoire"
            );
        }

        if (request.contenu() == null
                || request.contenu().isBlank()) {
            throw new MessageWebSocketInvalideException(
                    "CONTENU_VIDE",
                    "Le contenu du message est obligatoire"
            );
        }

        String contenuNormalise =
                request.contenu().trim();

        if (contenuNormalise.length()
                > TAILLE_MAXIMALE_MESSAGE) {
            throw new MessageWebSocketInvalideException(
                    "CONTENU_TROP_LONG",
                    "Le contenu ne doit pas dépasser "
                            + TAILLE_MAXIMALE_MESSAGE
                            + " caractères"
            );
        }
    }

    private WebSocketMessageResponse convertirEnResponse(
            Message message,
            WebSocketEventType type
    ) {
        return new WebSocketMessageResponse(
                type,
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
    @Transactional
    public MessageLuResult marquerConversationCommeLue(
            Long lecteurId,
            WebSocketMessageLuRequest request
    ) {
        if (request == null
                || request.type() != WebSocketEventType.MESSAGE_LU) {
            throw new MessageWebSocketInvalideException(
                    "TYPE_INVALIDE",
                    "Le type d'événement doit être MESSAGE_LU"
            );
        }

        if (request.expediteurId() == null) {
            throw new MessageWebSocketInvalideException(
                    "EXPEDITEUR_OBLIGATOIRE",
                    "L'identifiant de l'interlocuteur est obligatoire"
            );
        }

        if (request.expediteurId().equals(lecteurId)) {
            throw new MessageWebSocketInvalideException(
                    "LECTURE_INVALIDE",
                    "Un utilisateur ne peut pas déclarer ses propres messages comme lus"
            );
        }

        utilisateurRepository
                .findById(lecteurId)
                .orElseThrow(() ->
                        new MessageWebSocketInvalideException(
                                "LECTEUR_INTROUVABLE",
                                "L'utilisateur connecté n'existe plus"
                        )
                );

        utilisateurRepository
                .findById(request.expediteurId())
                .orElseThrow(() ->
                        new MessageWebSocketInvalideException(
                                "EXPEDITEUR_INTROUVABLE",
                                "L'interlocuteur demandé n'existe pas"
                        )
                );

        List<Message> messagesNonLus =
                messageRepository.findMessagesNonLus(
                        request.expediteurId(),
                        lecteurId,
                        StatutMessage.LU
                );

        if (messagesNonLus.isEmpty()) {
            WebSocketMessageLuResponse response =
                    new WebSocketMessageLuResponse(
                            WebSocketEventType.MESSAGE_LU,
                            lecteurId,
                            request.expediteurId(),
                            List.of(),
                            LocalDateTime.now()
                    );

            return new MessageLuResult(response, false);
        }

        messagesNonLus.forEach(
                message -> message.setStatut(
                        StatutMessage.LU
                )
        );

        List<Message> messagesMisAJour =
                messageRepository.saveAll(messagesNonLus);

        messageRepository.flush();

        List<Long> messageIds = messagesMisAJour
                .stream()
                .map(Message::getId)
                .toList();

        WebSocketMessageLuResponse response =
                new WebSocketMessageLuResponse(
                        WebSocketEventType.MESSAGE_LU,
                        lecteurId,
                        request.expediteurId(),
                        messageIds,
                        LocalDateTime.now()
                );

        return new MessageLuResult(response, true);
    }
}