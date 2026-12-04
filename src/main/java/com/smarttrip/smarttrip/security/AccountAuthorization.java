package com.smarttrip.smarttrip.security;

import com.smarttrip.smarttrip.enums.*;
import com.smarttrip.smarttrip.repository.*;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import java.time.Instant;

@Component
public class AccountAuthorization {
    private final AppUserRepository users;
    private final SchoolLicenseRepository licenses;
    public AccountAuthorization(AppUserRepository users, SchoolLicenseRepository licenses) {
        this.users = users;
        this.licenses = licenses;
    }
    @Transactional(readOnly = true)
    public boolean enabled(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()
                || authentication instanceof AnonymousAuthenticationToken) return false;
        return users.findByUsernameWithSchool(authentication.getName())
                .map(u -> u.isEnabled() && authentication.getPrincipal() instanceof SmartTripPrincipal p && p.matches(u)).orElse(false);
    }
    @Transactional(readOnly = true)
    public boolean ready(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()
                || authentication instanceof AnonymousAuthenticationToken) return false;
        var user = users.findByUsernameWithSchool(authentication.getName()).orElse(null);
        if (!(authentication.getPrincipal() instanceof SmartTripPrincipal p) || !p.matches(user) || !user.isEnabled() || user.isMustChangePassword()) return false;
        if (user.getRole() == Role.SUPER_ADMIN) return true;
        var school = user.getSchool();
        return school != null && school.isActive() && !licenses.findValidLicenses(
                school.getId(), LicenseStatus.ACTIVE, Instant.now()).isEmpty();
    }
}
