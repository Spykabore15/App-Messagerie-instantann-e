package com.example.messagerie.exception;

public class MessageWebSocketInvalideException
        extends RuntimeException {

    private static final long serialVersionUID = 1L;

    private final String code;

    public MessageWebSocketInvalideException(
            String code,
            String message
    ) {
        super(message);
        this.code = code;
    }

    public String getCode() {
        return code;
    }
}