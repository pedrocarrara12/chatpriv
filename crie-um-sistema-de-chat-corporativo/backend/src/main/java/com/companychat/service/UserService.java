package com.companychat.service;

import com.companychat.dto.UserDto;
import com.companychat.entity.User;
import com.companychat.exception.ResourceNotFoundException;
import com.companychat.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class UserService {
    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final LdapService ldapService;

    public UserService(UserRepository userRepository, UserMapper userMapper, LdapService ldapService) {
        this.userRepository = userRepository;
        this.userMapper = userMapper;
        this.ldapService = ldapService;
    }

    @Transactional
    public User syncLdapProfile(LdapUserProfile profile) {
        User user = userRepository.findByUsernameIgnoreCase(profile.username()).orElseGet(User::new);
        user.setUsername(profile.username());
        user.setDisplayName(profile.displayName());
        user.setEmail(profile.email());
        user.setDepartment(profile.department());
        return userRepository.save(user);
    }

    @Transactional(readOnly = true)
    public User findEntity(UUID id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario nao encontrado."));
    }

    @Transactional(readOnly = true)
    public User findEntityByUsername(String username) {
        return userRepository.findByUsernameIgnoreCase(username)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario nao encontrado."));
    }

    @Transactional(readOnly = true)
    public UserDto me(UUID id) {
        return userMapper.toDto(findEntity(id));
    }

    @Transactional
    public List<UserDto> contacts(String query) {
        if (query != null && !query.isBlank()) {
            ldapService.searchProfiles(query).forEach(this::syncLdapProfile);
        }
        List<User> users = query == null || query.isBlank()
                ? userRepository.findAllByOrderByDisplayNameAsc()
                : userRepository.findByUsernameContainingIgnoreCaseOrDisplayNameContainingIgnoreCaseOrderByDisplayNameAsc(query, query);
        return users.stream().map(userMapper::toDto).toList();
    }

    @Transactional
    public void setOnline(UUID userId, boolean online) {
        User user = findEntity(userId);
        user.setOnline(online);
        userRepository.save(user);
    }
}
