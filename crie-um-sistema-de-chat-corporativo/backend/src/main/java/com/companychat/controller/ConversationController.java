package com.companychat.controller;

import com.companychat.dto.ConversationDto;
import com.companychat.dto.MessageDto;
import com.companychat.dto.ReadReceiptRequest;
import com.companychat.security.AuthenticatedUser;
import com.companychat.service.ConversationService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/conversations")
public class ConversationController {
    private final ConversationService conversationService;

    public ConversationController(ConversationService conversationService) {
        this.conversationService = conversationService;
    }

    @GetMapping
    public List<ConversationDto> conversations(Authentication authentication) {
        return conversationService.list(currentUser(authentication).id());
    }

    @GetMapping("/{conversationId}/messages")
    public List<MessageDto> messages(Authentication authentication,
                                     @PathVariable UUID conversationId,
                                     @RequestParam(defaultValue = "100") int limit) {
        return conversationService.history(currentUser(authentication).id(), conversationId, limit);
    }

    @PatchMapping("/read")
    public Map<String, Integer> markRead(Authentication authentication, @Valid @RequestBody ReadReceiptRequest request) {
        int updated = conversationService.markAsRead(currentUser(authentication).id(), request.conversationId());
        return Map.of("updated", updated);
    }

    private AuthenticatedUser currentUser(Authentication authentication) {
        return (AuthenticatedUser) authentication.getPrincipal();
    }
}
