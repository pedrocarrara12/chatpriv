package com.companychat.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.ldap")
public record LdapProperties(
        String url,
        String baseDn,
        String managerDn,
        String managerPassword,
        String userSearchBase,
        String userSearchFilter,
        String displayNameAttribute,
        String emailAttribute,
        String departmentAttribute
) {
}
