package com.companychat.controller;

import com.companychat.dto.UserDto;
import com.companychat.security.AuthenticatedUser;
import com.companychat.service.UserService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserController {
    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/me")
    public UserDto me(Authentication authentication) {
        return userService.me(currentUser(authentication).id());
    }

    @GetMapping
    public List<UserDto> contacts(@RequestParam(required = false) String q) {
        return userService.contacts(q);
    }

    private AuthenticatedUser currentUser(Authentication authentication) {
        return (AuthenticatedUser) authentication.getPrincipal();
    }
}
