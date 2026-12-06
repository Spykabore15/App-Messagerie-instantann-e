package com.example.messagerie.dto.websocket;

import java.time.LocalDateTime;

public record WebSocketErrorResponse(
        WebSocketEventType type,
        String code,
        String message,
        LocalDateTime timestamp
) {
}