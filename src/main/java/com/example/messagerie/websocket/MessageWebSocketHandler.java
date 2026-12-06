package com.example.messagerie.websocket;
import com.example.messagerie.dto.websocket.MessageLuResult;
import com.example.messagerie.dto.websocket.WebSocketMessageLuRequest;
import tools.jackson.databind.JsonNode;
import com.example.messagerie.dto.websocket.MessageWebSocketResult;

import com.example.messagerie.dto.websocket.WebSocketConnectionResponse;
import com.example.messagerie.dto.websocket.WebSocketErrorResponse;
import com.example.messagerie.dto.websocket.WebSocketEventType;
import com.example.messagerie.dto.websocket.WebSocketMessageRequest;
import com.example.messagerie.dto.websocket.WebSocketMessageResponse;
import com.example.messagerie.entity.StatutMessage;
import com.example.messagerie.exception.MessageWebSocketInvalideException;
import com.example.messagerie.service.WebSocketMessageService;
import com.example.messagerie.dto.websocket.WebSocketPresenceResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.time.LocalDateTime;

@Component
public class MessageWebSocketHandler
        extends TextWebSocketHandler {

    private final JsonMapper jsonMapper;
    private final WebSocketSessionRegistry sessionRegistry;
    private final WebSocketMessageService messageService;

    public MessageWebSocketHandler(
            JsonMapper jsonMapper,
            WebSocketSessionRegistry sessionRegistry,
            WebSocketMessageService messageService
    ) {
        this.jsonMapper = jsonMapper;
        this.sessionRegistry = sessionRegistry;
        this.messageService = messageService;
    }

    @Override
    public void afterConnectionEstablished(
            WebSocketSession session
    ) throws Exception {

        Long utilisateurId = lireUtilisateurId(session);
        String username = lireUsername(session);

        WebSocketSession sessionEnregistree =
                sessionRegistry.enregistrer(
                        utilisateurId,
                        session
                );

        session.getAttributes().put(
                JwtHandshakeInterceptor.SESSION_ENREGISTREE_ID,
                sessionEnregistree.getId()
        );

        WebSocketConnectionResponse response =
                new WebSocketConnectionResponse(
                        WebSocketEventType.CONNEXION_ETABLIE,
                        utilisateurId,
                        username,
                        "Connexion WebSocket établie"
                );

        envoyerJson(sessionEnregistree, response);

        diffuserPresence(
                utilisateurId,
                username,
                true
        );

        System.out.println(
                "WebSocket ouvert : "
                        + username
                        + " [id="
                        + utilisateurId
                        + "]"
        );
    }

    @Override
    protected void handleTextMessage(
            WebSocketSession session,
            TextMessage message
    ) {
        try {
            JsonNode racine = jsonMapper.readTree(
                    message.getPayload()
            );

            JsonNode typeNode = racine.get("type");

            if (typeNode == null || typeNode.asText().isBlank()) {
                throw new MessageWebSocketInvalideException(
                        "TYPE_OBLIGATOIRE",
                        "Le type d'événement est obligatoire"
                );
            }

            WebSocketEventType type;

            try {
                type = WebSocketEventType.valueOf(
                        typeNode.asText()
                );
            } catch (IllegalArgumentException exception) {
                throw new MessageWebSocketInvalideException(
                        "TYPE_INCONNU",
                        "Le type d'événement n'est pas reconnu"
                );
            }

            switch (type) {
                case MESSAGE -> traiterNouveauMessage(
                        session,
                        message.getPayload()
                );

                case MESSAGE_LU -> traiterMessageLu(
                        session,
                        message.getPayload()
                );

                default -> throw new MessageWebSocketInvalideException(
                        "TYPE_NON_AUTORISE",
                        "Ce type d'événement ne peut pas être envoyé par le client"
                );
            }

        } catch (MessageWebSocketInvalideException exception) {
            envoyerErreur(
                    session,
                    exception.getCode(),
                    exception.getMessage()
            );

        } catch (JacksonException exception) {
            envoyerErreur(
                    session,
                    "JSON_INVALIDE",
                    "Le message JSON est invalide"
            );

        } catch (Exception exception) {
            envoyerErreur(
                    session,
                    "ERREUR_INTERNE",
                    "Le message n'a pas pu être traité"
            );
        }
    }

    private boolean livrerAuDestinataire(
            WebSocketMessageResponse message
    ) {
        return sessionRegistry
                .trouver(message.destinataireId())
                .map(sessionDestinataire -> {
                    try {
                        envoyerJson(
                                sessionDestinataire,
                                message
                        );

                        return true;

                    } catch (IOException exception) {
                        sessionRegistry.retirer(
                                message.destinataireId(),
                                sessionDestinataire.getId()
                        );

                        return false;
                    }
                })
                .orElse(false);
    }

    @Override
    public void handleTransportError(
            WebSocketSession session,
            Throwable exception
    ) throws Exception {

        Long utilisateurId =
                lireUtilisateurIdOptionnel(session);

        String username =
                lireUsernameOptionnel(session);

        if (utilisateurId != null) {
            boolean sessionRetiree =
                    sessionRegistry.retirer(
                            utilisateurId,
                            lireSessionEnregistreeId(session)
                    );

            if (sessionRetiree
                    && !sessionRegistry.estConnecte(
                            utilisateurId
                    )) {
                diffuserPresence(
                        utilisateurId,
                        username,
                        false
                );
            }
        }

        if (session.isOpen()) {
            session.close(
                    CloseStatus.SERVER_ERROR
            );
        }
    }

    @Override
    public void afterConnectionClosed(
            WebSocketSession session,
            CloseStatus status
    ) {
        Long utilisateurId =
                lireUtilisateurIdOptionnel(session);

        String username =
                lireUsernameOptionnel(session);

        if (utilisateurId != null) {
            boolean sessionRetiree =
                    sessionRegistry.retirer(
                            utilisateurId,
                            lireSessionEnregistreeId(session)
                    );

            if (sessionRetiree
                    && !sessionRegistry.estConnecte(
                            utilisateurId
                    )) {
                diffuserPresence(
                        utilisateurId,
                        username,
                        false
                );
            }
        }

        System.out.println(
                "WebSocket fermé : "
                        + username
                        + " [code="
                        + status.getCode()
                        + "]"
        );
    }

    private void envoyerErreur(
            WebSocketSession session,
            String code,
            String message
    ) {
        WebSocketErrorResponse erreur =
                new WebSocketErrorResponse(
                        WebSocketEventType.ERREUR,
                        code,
                        message,
                        LocalDateTime.now()
                );

        try {
            envoyerJson(session, erreur);
        } catch (IOException exception) {
            try {
                session.close(
                        CloseStatus.SERVER_ERROR
                );
            } catch (IOException ignored) {
                // La session ne peut plus être utilisée.
            }
        }
    }

    private void envoyerJson(
            WebSocketSession session,
            Object valeur
    ) throws IOException {
        String json =
                jsonMapper.writeValueAsString(valeur);

        session.sendMessage(
                new TextMessage(json)
        );
    }

    private Long lireUtilisateurId(
            WebSocketSession session
    ) {
        Long utilisateurId =
                lireUtilisateurIdOptionnel(session);

        if (utilisateurId == null) {
            throw new IllegalStateException(
                    "Identifiant absent de la session"
            );
        }

        return utilisateurId;
    }

    private Long lireUtilisateurIdOptionnel(
            WebSocketSession session
    ) {
        Object valeur = session.getAttributes()
                .get(JwtHandshakeInterceptor.UTILISATEUR_ID);

        if (valeur instanceof Long utilisateurId) {
            return utilisateurId;
        }

        if (valeur instanceof Number nombre) {
            return nombre.longValue();
        }

        return null;
    }

    private String lireUsername(
            WebSocketSession session
    ) {
        Object valeur = session.getAttributes()
                .get(JwtHandshakeInterceptor.USERNAME);

        if (valeur instanceof String username
                && !username.isBlank()) {
            return username;
        }

        throw new IllegalStateException(
                "Username absent de la session"
        );
    }

    private String lireUsernameOptionnel(
            WebSocketSession session
    ) {
        Object valeur = session.getAttributes()
                .get(JwtHandshakeInterceptor.USERNAME);

        return valeur instanceof String username
                ? username
                : "inconnu";
    }

    private String lireSessionEnregistreeId(
            WebSocketSession session
    ) {
        Object valeur = session.getAttributes()
                .get(
                        JwtHandshakeInterceptor
                                .SESSION_ENREGISTREE_ID
                );

        return valeur instanceof String id
                ? id
                : session.getId();
    }
    
    private void diffuserPresence(
            Long utilisateurId,
            String username,
            boolean connecte
    ) {
        WebSocketPresenceResponse evenement =
                new WebSocketPresenceResponse(
                        WebSocketEventType.PRESENCE,
                        utilisateurId,
                        username,
                        connecte
                );

        for (WebSocketSession session
                : sessionRegistry.listerSessionsActives()) {

            try {
                envoyerJson(session, evenement);

            } catch (IOException exception) {
                Long sessionUtilisateurId =
                        lireUtilisateurIdOptionnel(session);

                if (sessionUtilisateurId != null) {
                    sessionRegistry.retirer(
                            sessionUtilisateurId,
                            session.getId()
                    );
                }
            }
        }
    }
    
    private void traiterNouveauMessage(
            WebSocketSession session,
            String json
    ) throws IOException {

        Long expediteurId = lireUtilisateurId(session);

        WebSocketMessageRequest request =
                jsonMapper.readValue(
                        json,
                        WebSocketMessageRequest.class
                );

        MessageWebSocketResult resultat =
                messageService.enregistrerMessage(
                        expediteurId,
                        request
                );

        WebSocketMessageResponse messageInitial =
                resultat.response();

        WebSocketMessageResponse tentativeLivraison =
                new WebSocketMessageResponse(
                        WebSocketEventType.MESSAGE,
                        messageInitial.messageId(),
                        messageInitial.expediteurId(),
                        messageInitial.expediteurUsername(),
                        messageInitial.destinataireId(),
                        messageInitial.destinataireUsername(),
                        messageInitial.contenu(),
                        messageInitial.dateEnvoi(),
                        StatutMessage.LIVRE
                );

        boolean livre =
                livrerAuDestinataire(tentativeLivraison);
        WebSocketMessageResponse confirmation;

        if (livre) {
            WebSocketMessageResponse messageLivre =
                    messageService.marquerLivre(
                            messageInitial.messageId(),
                            WebSocketEventType.MESSAGE
                    );

            confirmation =
                    messageService.creerConfirmation(
                            messageLivre,
                            StatutMessage.LIVRE
                    );

        } else {
            confirmation =
                    messageService.creerConfirmation(
                            messageInitial,
                            StatutMessage.ENVOYE
                    );
        }

        envoyerJson(session, confirmation);
    }
    
    private void traiterMessageLu(
            WebSocketSession session,
            String json
    ) throws IOException {

        Long lecteurId = lireUtilisateurId(session);

        WebSocketMessageLuRequest request =
                jsonMapper.readValue(
                        json,
                        WebSocketMessageLuRequest.class
                );

        MessageLuResult resultat =
                messageService.marquerConversationCommeLue(
                        lecteurId,
                        request
                );

        /*
         * Le lecteur reçoit également la confirmation.
         * Son interface peut donc actualiser les données locales.
         */
        envoyerJson(session, resultat.response());

        if (!resultat.modificationEffectuee()) {
            return;
        }

        sessionRegistry
                .trouver(request.expediteurId())
                .ifPresent(sessionExpediteur -> {
                    try {
                        envoyerJson(
                                sessionExpediteur,
                                resultat.response()
                        );
                    } catch (IOException exception) {
                        sessionRegistry.retirer(
                                request.expediteurId(),
                                sessionExpediteur.getId()
                        );
                    }
                });
    }
    
}