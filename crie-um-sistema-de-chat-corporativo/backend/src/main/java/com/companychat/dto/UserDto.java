package com.companychat.dto;

import java.util.UUID;

public record UserDto(
        UUID id,
        String username,
        String displayName,
        String email,
        String department,
        boolean online
) {
}
