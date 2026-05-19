package com.companychat.controller;

import com.companychat.dto.MessageDto;
import com.companychat.dto.ReadReceiptRequest;
import com.companychat.dto.SendMessageRequest;
import com.companychat.security.AuthenticatedUser;
import com.companychat.service.ConversationService;
import jakarta.validation.Valid;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

import java.security.Principal;
import java.util.Map;

@Controller
public class ChatWebSocketController {
    private final ConversationService conversationService;
    private final SimpMessagingTemplate messagingTemplate;

    public ChatWebSocketController(ConversationService conversationService, SimpMessagingTemplate messagingTemplate) {
        this.conversationService = conversationService;
        this.messagingTemplate = messagingTemplate;
    }

    @MessageMapping("/chat.send")
    public void send(@Valid SendMessageRequest request, Principal principal) {
        AuthenticatedUser user = currentUser(principal);
        MessageDto message = conversationService.send(user.id(), request);
        messagingTemplate.convertAndSendToUser(message.recipient().username(), "/queue/messages", message);
        messagingTemplate.convertAndSendToUser(message.sender().username(), "/queue/messages", message);
    }

    @MessageMapping("/chat.read")
    public void read(@Valid ReadReceiptRequest request, Principal principal) {
        AuthenticatedUser user = currentUser(principal);
        int updated = conversationService.markAsRead(user.id(), request.conversationId());
        messagingTemplate.convertAndSend("/topic/read-receipts/" + request.conversationId(), Map.of("updated", updated));
    }

    private AuthenticatedUser currentUser(Principal principal) {
        return (AuthenticatedUser) ((org.springframework.security.core.Authentication) principal).getPrincipal();
    }
}
