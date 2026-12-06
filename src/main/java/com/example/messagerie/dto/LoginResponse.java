package com.example.messagerie.dto;

public record LoginResponse(
        Long utilisateurId,
        String username,
        String token,
        String type,
        long expirationMs
) {
}