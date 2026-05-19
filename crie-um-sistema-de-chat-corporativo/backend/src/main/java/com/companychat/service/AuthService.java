package com.companychat.service;

import com.companychat.config.AppProperties;
import com.companychat.dto.AuthResponse;
import com.companychat.dto.LoginRequest;
import com.companychat.entity.User;
import com.companychat.exception.AuthenticationFailedException;
import com.companychat.security.JwtService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {
    private final LdapService ldapService;
    private final UserService userService;
    private final UserMapper userMapper;
    private final JwtService jwtService;
    private final AppProperties appProperties;

    public AuthService(LdapService ldapService,
                       UserService userService,
                       UserMapper userMapper,
                       JwtService jwtService,
                       AppProperties appProperties) {
        this.ldapService = ldapService;
        this.userService = userService;
        this.userMapper = userMapper;
        this.jwtService = jwtService;
        this.appProperties = appProperties;
    }

    @Transactional
    public AuthResponse login(LoginRequest request) {
        LdapUserProfile profile = appProperties.auth().devEnabled()
                ? devProfile(request)
                : ldapService.authenticateAndLoadProfile(request.username(), request.password());
        User user = userService.syncLdapProfile(profile);
        user.setOnline(true);
        String token = jwtService.generateToken(user.getId(), user.getUsername());
        return new AuthResponse(token, "Bearer", jwtService.expirationSeconds(), userMapper.toDto(user));
    }

    private LdapUserProfile devProfile(LoginRequest request) {
        if (!appProperties.auth().devUsername().equalsIgnoreCase(request.username().trim())
                || !appProperties.auth().devPassword().equals(request.password())) {
            throw new AuthenticationFailedException("Usuario ou senha invalidos para o modo dev.");
        }
        String username = request.username().trim();
        return new LdapUserProfile(username, "Usuario de Teste", username + "@local.dev", "Desenvolvimento");
    }
}
