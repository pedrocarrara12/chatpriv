package com.companychat.service;

import com.companychat.dto.UserDto;
import com.companychat.entity.User;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {
    public UserDto toDto(User user) {
        return new UserDto(
                user.getId(),
                user.getUsername(),
                user.getDisplayName(),
                user.getEmail(),
                user.getDepartment(),
                user.isOnline()
        );
    }
}
