package com.companychat.controller;

import com.companychat.dto.MessageDto;
import com.companychat.dto.SendMessageRequest;
import com.companychat.security.AuthenticatedUser;
import com.companychat.service.ConversationService;
import jakarta.validation.Valid;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/messages")
public class MessageController {
    private final ConversationService conversationService;
    private final SimpMessagingTemplate messagingTemplate;

    public MessageController(ConversationService conversationService, SimpMessagingTemplate messagingTemplate) {
        this.conversationService = conversationService;
        this.messagingTemplate = messagingTemplate;
    }

    @PostMapping
    public MessageDto send(Authentication authentication, @Valid @RequestBody SendMessageRequest request) {
        MessageDto message = conversationService.send(currentUser(authentication).id(), request);
        messagingTemplate.convertAndSendToUser(message.recipient().username(), "/queue/messages", message);
        messagingTemplate.convertAndSendToUser(message.sender().username(), "/queue/messages", message);
        return message;
    }

    private AuthenticatedUser currentUser(Authentication authentication) {
        return (AuthenticatedUser) authentication.getPrincipal();
    }
}
