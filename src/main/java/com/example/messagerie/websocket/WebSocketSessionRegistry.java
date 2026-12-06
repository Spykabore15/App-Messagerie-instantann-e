package com.example.messagerie.websocket;

import org.springframework.stereotype.Component;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.ConcurrentWebSocketSessionDecorator;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

@Component
public class WebSocketSessionRegistry {

    private static final int LIMITE_ENVOI_MILLISECONDES =
            10_000;

    private static final int LIMITE_BUFFER_OCTETS =
            512 * 1024;

    private final ConcurrentMap<Long, WebSocketSession> sessions =
            new ConcurrentHashMap<>();

    public WebSocketSession enregistrer(
            Long utilisateurId,
            WebSocketSession nouvelleSession
    ) {
        WebSocketSession sessionSecurisee =
                new ConcurrentWebSocketSessionDecorator(
                        nouvelleSession,
                        LIMITE_ENVOI_MILLISECONDES,
                        LIMITE_BUFFER_OCTETS
                );

        WebSocketSession ancienneSession =
                sessions.put(
                        utilisateurId,
                        sessionSecurisee
                );

        if (ancienneSession != null
                && ancienneSession.isOpen()) {
            fermerSilencieusement(ancienneSession);
        }

        return sessionSecurisee;
    }

    public Optional<WebSocketSession> trouver(
            Long utilisateurId
    ) {
        WebSocketSession session =
                sessions.get(utilisateurId);

        if (session == null) {
            return Optional.empty();
        }

        if (!session.isOpen()) {
            sessions.remove(utilisateurId, session);
            return Optional.empty();
        }

        return Optional.of(session);
    }

    public boolean estConnecte(Long utilisateurId) {
        return trouver(utilisateurId).isPresent();
    }

    public Set<Long> listerIdsConnectes() {
        nettoyerSessionsFermees();

        return Set.copyOf(sessions.keySet());
    }

    public Iterable<WebSocketSession> listerSessionsActives() {
        nettoyerSessionsFermees();

        /*
         * La copie évite de parcourir directement la map
         * pendant qu'une connexion ou déconnexion la modifie.
         */
        return new ArrayList<>(sessions.values());
    }

    public boolean retirer(
            Long utilisateurId,
            String sessionId
    ) {
        final boolean[] retiree = {false};

        sessions.computeIfPresent(
                utilisateurId,
                (id, sessionEnregistree) -> {
                    if (sessionEnregistree
                            .getId()
                            .equals(sessionId)) {
                        retiree[0] = true;
                        return null;
                    }

                    return sessionEnregistree;
                }
        );

        return retiree[0];
    }

    public int nombreUtilisateursConnectes() {
        nettoyerSessionsFermees();
        return sessions.size();
    }

    private void nettoyerSessionsFermees() {
        sessions.forEach((utilisateurId, session) -> {
            if (!session.isOpen()) {
                sessions.remove(utilisateurId, session);
            }
        });
    }

    private void fermerSilencieusement(
            WebSocketSession session
    ) {
        try {
            session.close();
        } catch (IOException exception) {
            // La session était probablement déjà fermée.
        }
    }
}