package com.example.messagerie.dto.websocket;

import java.time.LocalDateTime;
import java.util.List;

public record WebSocketMessageLuResponse(
        WebSocketEventType type,
        Long lecteurId,
        Long expediteurId,
        List<Long> messageIds,
        LocalDateTime dateLecture
) {
}