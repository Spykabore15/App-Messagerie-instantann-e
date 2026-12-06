package com.example.messagerie.dto.websocket;

public record MessageLuResult(
        WebSocketMessageLuResponse response,
        boolean modificationEffectuee
) {
}