package com.example.messagerie.dto.websocket;

public record WebSocketMessageRequest(
        WebSocketEventType type,
        Long destinataireId,
        String contenu
) {
}