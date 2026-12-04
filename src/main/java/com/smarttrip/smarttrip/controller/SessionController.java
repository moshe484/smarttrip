package com.smarttrip.smarttrip.controller;

import com.smarttrip.smarttrip.dto.response.UserResponse;
import com.smarttrip.smarttrip.mapper.UserMapper;
import com.smarttrip.smarttrip.service.SchoolAccessService;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
public class SessionController {
    private final SchoolAccessService access;
    private final UserMapper mapper;
    private final com.smarttrip.smarttrip.repository.SchoolLicenseRepository licenses;
    public SessionController(SchoolAccessService access, UserMapper mapper, com.smarttrip.smarttrip.repository.SchoolLicenseRepository licenses) {
        this.access = access;
        this.mapper = mapper;
        this.licenses = licenses;
    }
    @GetMapping(value = "/api/me", params = "!subscription")
    @Transactional(readOnly = true)
    public UserResponse me() {
        return mapper.toResponse(access.actor());
    }
    @GetMapping("/api/csrf")
    public Map<String, String> csrf(CsrfToken token) {
        return Map.of("headerName", token.getHeaderName(),
                "parameterName", token.getParameterName(), "token", token.getToken());
    }
    @GetMapping(value = "/api/me", params = "subscription=true")
    @Transactional(readOnly = true)
    public Map<String, Boolean> subscription() {
        var user = access.readyActor();
        var school = user.getSchool();
        boolean schoolActive = school != null && school.isActive();
        boolean active = user.getRole() == com.smarttrip.smarttrip.enums.Role.SUPER_ADMIN ||
                (schoolActive && !licenses.findValidLicenses(school.getId(),
                    com.smarttrip.smarttrip.enums.LicenseStatus.ACTIVE, java.time.Instant.now()).isEmpty());
        return Map.of("active", active, "schoolActive", schoolActive);
    }
}
