package com.example.messagerie.dto;

import java.time.LocalDateTime;

public record UtilisateurResponse(
        Long id,
        String username,
        LocalDateTime dateCreation,
        boolean connecte
) {
}