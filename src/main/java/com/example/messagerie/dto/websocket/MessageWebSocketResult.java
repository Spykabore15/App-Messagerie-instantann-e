package com.example.messagerie.dto.websocket;

import com.example.messagerie.entity.Message;

public record MessageWebSocketResult(
        Message message,
        WebSocketMessageResponse response
) {
}