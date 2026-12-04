package com.smarttrip.smarttrip.config;

import com.smarttrip.smarttrip.entity.AppUser;
import com.smarttrip.smarttrip.enums.Role;
import com.smarttrip.smarttrip.repository.AppUserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class SuperAdminInitializer implements ApplicationRunner {
    private final AppUserRepository users;
    private final PasswordEncoder encoder;
    private final String username;
    private final String password;
    public SuperAdminInitializer(AppUserRepository users, PasswordEncoder encoder,
            @Value("${SMARTTRIP_ADMIN_USERNAME:}") String username,
            @Value("${SMARTTRIP_ADMIN_PASSWORD:}") String password) {
        this.users = users;
        this.encoder = encoder;
        this.username = username;
        this.password = password;
    }
    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (!users.findByRoleAndSchoolIsNull(Role.SUPER_ADMIN).isEmpty()) return;
        if (username.isBlank() && password.isEmpty()) {
            throw new IllegalStateException("Initial administrator credentials must be supplied for an empty database");
        }
        if (username.isBlank() || username.length() > 100 || password.length() < 12
                || password.length() > 128 || password.isBlank()) {
            throw new IllegalStateException("Invalid initial administrator configuration");
        }
        if (users.existsByUsername(username)) {
            throw new IllegalStateException("Initial administrator username already exists");
        }
        var user = new AppUser();
        user.setUsername(username);
        user.setPasswordHash(encoder.encode(password));
        user.setFullName("מנהל מערכת ראשי");
        user.setRole(Role.SUPER_ADMIN);
        user.setEnabled(true);
        user.setMustChangePassword(true);
        users.saveAndFlush(user);
    }
}
