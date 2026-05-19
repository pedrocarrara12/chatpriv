package com.companychat.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app")
public record AppProperties(
        Jwt jwt,
        Cors cors,
        Auth auth
) {
    public record Jwt(String secret, long expirationSeconds) {
    }

    public record Cors(String allowedOrigins) {
    }

    public record Auth(boolean devEnabled, String devUsername, String devPassword) {
    }
}
