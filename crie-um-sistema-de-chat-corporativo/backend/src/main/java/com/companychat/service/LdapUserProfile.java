package com.companychat.service;

public record LdapUserProfile(
        String username,
        String displayName,
        String email,
        String department
) {
}
