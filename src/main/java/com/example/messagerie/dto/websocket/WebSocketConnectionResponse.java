package com.example.messagerie.dto.websocket;

public record WebSocketConnectionResponse(
        WebSocketEventType type,
        Long utilisateurId,
        String username,
        String message
) {
}