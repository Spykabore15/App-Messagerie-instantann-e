package com.example.messagerie.dto.websocket;

import com.example.messagerie.entity.StatutMessage;

import java.time.LocalDateTime;

public record WebSocketMessageResponse(
        WebSocketEventType type,
        Long messageId,
        Long expediteurId,
        String expediteurUsername,
        Long destinataireId,
        String destinataireUsername,
        String contenu,
        LocalDateTime dateEnvoi,
        StatutMessage statut
) {
}