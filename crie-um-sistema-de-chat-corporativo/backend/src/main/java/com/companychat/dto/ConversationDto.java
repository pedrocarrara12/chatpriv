package com.companychat.dto;

import java.time.Instant;
import java.util.UUID;

public record ConversationDto(
        UUID id,
        UserDto participant,
        MessageDto lastMessage,
        Instant updatedAt
) {
}
