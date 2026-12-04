package com.smarttrip.smarttrip.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.core.env.Environment;

@Configuration(proxyBeanMethods = false)
@Profile("prod")
public class ProductionSettingsGuard {

    public ProductionSettingsGuard(Environment env) {
        require(env, "DB_URL");
        require(env, "DB_USERNAME");
        require(env, "DB_PASSWORD");
        require(env, "SMARTTRIP_STORAGE_ROOT");
        String url = require(env, "spring.datasource.url");
        if (!url.startsWith("jdbc:postgresql:")) {
            throw new IllegalStateException("Production requires PostgreSQL");
        }
        require(env, "spring.datasource.username");
        require(env, "spring.datasource.password");
        if (!"validate".equals(env.getProperty("spring.jpa.hibernate.ddl-auto"))) {
            throw new IllegalStateException("Production requires Hibernate validate");
        }
        if (!env.getProperty("server.servlet.session.cookie.secure", Boolean.class, false)) {
            throw new IllegalStateException("Production requires secure cookies");
        }
    }

    private static String require(Environment env, String key) {
        String value = env.getProperty(key);
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Missing production setting: " + key);
        }
        return value;
    }
}
