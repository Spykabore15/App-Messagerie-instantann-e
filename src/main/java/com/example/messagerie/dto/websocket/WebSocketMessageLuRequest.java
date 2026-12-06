package com.example.messagerie.dto.websocket;

public record WebSocketMessageLuRequest(
        WebSocketEventType type,
        Long expediteurId
) {
}