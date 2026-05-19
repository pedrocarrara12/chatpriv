package com.companychat.service;

import com.companychat.security.AuthenticatedUser;
import org.springframework.context.event.EventListener;
import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.messaging.SessionConnectEvent;
import org.springframework.web.socket.messaging.SessionDisconnectEvent;

@Component
public class PresenceEventListener {
    private final UserService userService;

    public PresenceEventListener(UserService userService) {
        this.userService = userService;
    }

    @EventListener
    public void onConnect(SessionConnectEvent event) {
        AuthenticatedUser user = currentUser(event);
        if (user != null) {
            userService.setOnline(user.id(), true);
        }
    }

    @EventListener
    public void onDisconnect(SessionDisconnectEvent event) {
        AuthenticatedUser user = currentUser(event);
        if (user != null) {
            userService.setOnline(user.id(), false);
        }
    }

    private AuthenticatedUser currentUser(org.springframework.context.ApplicationEvent event) {
        SimpMessageHeaderAccessor accessor = SimpMessageHeaderAccessor.wrap((org.springframework.messaging.Message<?>) event.getSource());
        if (accessor.getUser() instanceof org.springframework.security.core.Authentication authentication
                && authentication.getPrincipal() instanceof AuthenticatedUser user) {
            return user;
        }
        return null;
    }
}
