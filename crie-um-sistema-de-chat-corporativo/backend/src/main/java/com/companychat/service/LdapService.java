package com.companychat.service;

import com.companychat.config.LdapProperties;
import com.companychat.exception.AuthenticationFailedException;
import org.springframework.ldap.core.AttributesMapper;
import org.springframework.ldap.core.LdapTemplate;
import org.springframework.ldap.support.LdapEncoder;
import org.springframework.stereotype.Service;

import javax.naming.NamingException;
import javax.naming.directory.Attribute;
import javax.naming.directory.Attributes;
import java.util.List;
import java.util.Locale;

import static org.springframework.ldap.query.LdapQueryBuilder.query;

@Service
public class LdapService {
    private final LdapTemplate ldapTemplate;
    private final LdapProperties properties;

    public LdapService(LdapTemplate ldapTemplate, LdapProperties properties) {
        this.ldapTemplate = ldapTemplate;
        this.properties = properties;
    }

    public LdapUserProfile authenticateAndLoadProfile(String username, String password) {
        String safeUsername = LdapEncoder.filterEncode(username);
        String filter = properties.userSearchFilter().replace("{0}", safeUsername);
        boolean authenticated = ldapTemplate.authenticate(properties.userSearchBase(), filter, password);
        if (!authenticated) {
            throw new AuthenticationFailedException("Usuario ou senha invalidos.");
        }
        return findProfile(username);
    }

    public LdapUserProfile findProfile(String username) {
        List<LdapUserProfile> profiles = ldapTemplate.search(
                query().base(properties.userSearchBase()).filter(properties.userSearchFilter(), username),
                profileMapper(username)
        );
        return profiles.stream()
                .findFirst()
                .orElseThrow(() -> new AuthenticationFailedException("Usuario autenticado, mas perfil LDAP nao encontrado."));
    }

    public List<LdapUserProfile> searchProfiles(String term) {
        String safeTerm = LdapEncoder.filterEncode(term == null ? "" : term.toLowerCase(Locale.ROOT));
        String filter = "(&(objectClass=person)(|"
                + "(" + properties.displayNameAttribute() + "=*" + safeTerm + "*)"
                + "(" + properties.emailAttribute() + "=*" + safeTerm + "*)"
                + "(sAMAccountName=*" + safeTerm + "*)"
                + "(uid=*" + safeTerm + "*)))";
        AttributesMapper<LdapUserProfile> mapper = attributes -> new LdapUserProfile(
                firstPresent(attributes, "sAMAccountName", "uid", "userPrincipalName"),
                value(attributes, properties.displayNameAttribute(), "Sem nome"),
                value(attributes, properties.emailAttribute(), null),
                value(attributes, properties.departmentAttribute(), null)
        );
        return ldapTemplate.search(properties.userSearchBase(), filter, mapper)
                .stream()
                .filter(profile -> profile.username() != null && !profile.username().isBlank())
                .toList();
    }

    private AttributesMapper<LdapUserProfile> profileMapper(String username) {
        return attributes -> new LdapUserProfile(
                username,
                value(attributes, properties.displayNameAttribute(), username),
                value(attributes, properties.emailAttribute(), null),
                value(attributes, properties.departmentAttribute(), null)
        );
    }

    private String value(Attributes attributes, String name, String defaultValue) throws NamingException {
        Attribute attribute = attributes.get(name);
        if (attribute == null || attribute.get() == null) {
            return defaultValue;
        }
        return attribute.get().toString();
    }

    private String firstPresent(Attributes attributes, String... names) throws NamingException {
        for (String name : names) {
            String value = value(attributes, name, null);
            if (value != null && !value.isBlank()) {
                return value;
            }
        }
        return null;
    }
}
