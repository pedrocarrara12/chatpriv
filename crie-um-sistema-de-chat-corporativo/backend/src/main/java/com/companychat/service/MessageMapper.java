package com.companychat.service;

import com.companychat.dto.MessageDto;
import com.companychat.entity.Message;
import org.springframework.stereotype.Component;

@Component
public class MessageMapper {
    private final UserMapper userMapper;

    public MessageMapper(UserMapper userMapper) {
        this.userMapper = userMapper;
    }

    public MessageDto toDto(Message message) {
        return new MessageDto(
                message.getId(),
                message.getConversation().getId(),
                userMapper.toDto(message.getSender()),
                userMapper.toDto(message.getRecipient()),
                message.getContent(),
                message.getSentAt(),
                message.getReadAt()
        );
    }
}
