package com.companychat.dto;

import java.time.Instant;
import java.util.UUID;

public record MessageDto(
        UUID id,
        UUID conversationId,
        UserDto sender,
        UserDto recipient,
        String content,
        Instant sentAt,
        Instant readAt
) {
}
