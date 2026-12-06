package com.example.messagerie.dto.websocket;

public record WebSocketPresenceResponse(
        WebSocketEventType type,
        Long utilisateurId,
        String username,
        boolean connecte
) {
}