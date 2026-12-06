package com.example.messagerie.controller;

import com.example.messagerie.dto.MessageResponse;
import com.example.messagerie.service.MessageService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/messages")
public class MessageController {

    private final MessageService messageService;

    public MessageController(
            MessageService messageService
    ) {
        this.messageService = messageService;
    }

    @GetMapping("/{interlocuteurId}")
    public ResponseEntity<List<MessageResponse>>
    recupererConversation(
            @PathVariable Long interlocuteurId,
            Authentication authentication
    ) {
        return ResponseEntity.ok(
                messageService.recupererConversation(
                        authentication.getName(),
                        interlocuteurId
                )
        );
    }
}