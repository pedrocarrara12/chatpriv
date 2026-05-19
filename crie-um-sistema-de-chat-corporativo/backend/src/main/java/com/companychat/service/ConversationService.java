package com.companychat.service;

import com.companychat.dto.ConversationDto;
import com.companychat.dto.MessageDto;
import com.companychat.dto.SendMessageRequest;
import com.companychat.entity.Conversation;
import com.companychat.entity.Message;
import com.companychat.entity.User;
import com.companychat.exception.ResourceNotFoundException;
import com.companychat.repository.ConversationRepository;
import com.companychat.repository.MessageRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

@Service
public class ConversationService {
    private final ConversationRepository conversationRepository;
    private final MessageRepository messageRepository;
    private final UserService userService;
    private final UserMapper userMapper;
    private final MessageMapper messageMapper;

    public ConversationService(ConversationRepository conversationRepository,
                               MessageRepository messageRepository,
                               UserService userService,
                               UserMapper userMapper,
                               MessageMapper messageMapper) {
        this.conversationRepository = conversationRepository;
        this.messageRepository = messageRepository;
        this.userService = userService;
        this.userMapper = userMapper;
        this.messageMapper = messageMapper;
    }

    @Transactional(readOnly = true)
    public List<ConversationDto> list(UUID currentUserId) {
        User currentUser = userService.findEntity(currentUserId);
        return conversationRepository.findAllForUser(currentUser).stream()
                .map(conversation -> toDto(conversation, currentUser))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<MessageDto> history(UUID currentUserId, UUID conversationId, int limit) {
        User currentUser = userService.findEntity(currentUserId);
        Conversation conversation = findConversationForUser(conversationId, currentUser);
        return messageRepository.findByConversationOrderBySentAtAsc(conversation, PageRequest.of(0, Math.min(limit, 200)))
                .stream()
                .sorted(Comparator.comparing(Message::getSentAt))
                .map(messageMapper::toDto)
                .toList();
    }

    @Transactional
    public MessageDto send(UUID senderId, SendMessageRequest request) {
        User sender = userService.findEntity(senderId);
        User recipient = userService.findEntity(request.recipientId());
        Conversation conversation = findOrCreate(sender, recipient);
        Message message = new Message();
        message.setConversation(conversation);
        message.setSender(sender);
        message.setRecipient(recipient);
        message.setContent(request.content());
        Message saved = messageRepository.save(message);
        conversation.setUpdatedAt(Instant.now());
        conversationRepository.save(conversation);
        return messageMapper.toDto(saved);
    }

    @Transactional
    public int markAsRead(UUID currentUserId, UUID conversationId) {
        User currentUser = userService.findEntity(currentUserId);
        Conversation conversation = findConversationForUser(conversationId, currentUser);
        return messageRepository.markConversationAsRead(conversation, currentUser, Instant.now());
    }

    private Conversation findOrCreate(User first, User second) {
        return conversationRepository.findBetween(first, second).orElseGet(() -> {
            Conversation conversation = new Conversation();
            if (first.getId().compareTo(second.getId()) < 0) {
                conversation.setParticipantA(first);
                conversation.setParticipantB(second);
            } else {
                conversation.setParticipantA(second);
                conversation.setParticipantB(first);
            }
            return conversationRepository.save(conversation);
        });
    }

    private Conversation findConversationForUser(UUID conversationId, User user) {
        Conversation conversation = conversationRepository.findById(conversationId)
                .orElseThrow(() -> new ResourceNotFoundException("Conversa nao encontrada."));
        if (!conversation.getParticipantA().getId().equals(user.getId()) && !conversation.getParticipantB().getId().equals(user.getId())) {
            throw new ResourceNotFoundException("Conversa nao encontrada.");
        }
        return conversation;
    }

    private ConversationDto toDto(Conversation conversation, User currentUser) {
        User participant = conversation.getParticipantA().getId().equals(currentUser.getId())
                ? conversation.getParticipantB()
                : conversation.getParticipantA();
        MessageDto lastMessage = messageRepository.findFirstByConversationOrderBySentAtDesc(conversation)
                .map(messageMapper::toDto)
                .orElse(null);
        return new ConversationDto(conversation.getId(), userMapper.toDto(participant), lastMessage, conversation.getUpdatedAt());
    }
}
