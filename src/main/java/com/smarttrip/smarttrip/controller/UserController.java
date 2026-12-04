package com.smarttrip.smarttrip.controller;

import com.smarttrip.smarttrip.dto.request.*;
import com.smarttrip.smarttrip.dto.response.*;
import com.smarttrip.smarttrip.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
public class UserController {
    private final UserService service;

    public UserController(UserService service) {
        this.service = service;
    }

    @GetMapping("/api/schools/{schoolId}/users")
    public List<UserResponse> list(@PathVariable("schoolId") Long schoolId) {
        return service.list(schoolId);
    }

    @GetMapping("/api/schools/{schoolId}/users/{id}")
    public UserResponse get(@PathVariable("schoolId") Long schoolId, @PathVariable("id") Long id) {
        return service.get(schoolId, id);
    }

    @PostMapping("/api/schools/{schoolId}/users")
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse create(@PathVariable("schoolId") Long schoolId, @Valid @RequestBody CreateUserRequest request) {
        return service.create(schoolId, request);
    }

    @PutMapping("/api/schools/{schoolId}/users/{id}")
    public UserResponse update(@PathVariable("schoolId") Long schoolId, @PathVariable("id") Long id, @Valid @RequestBody UpdateUserRequest request) {
        return service.update(schoolId, id, request);
    }

    @PostMapping("/api/me/password")
    public UserResponse changePassword(@Valid @RequestBody ChangePasswordRequest request) {
        return service.changePassword(request);
    }
    @PostMapping("/api/schools/{schoolId}/users/{id}/credentials")
    public UserResponse resetCredentials(@PathVariable("schoolId") Long schoolId, @PathVariable("id") Long id, @Valid @RequestBody ResetCredentialsRequest request) {
        return service.resetCredentials(schoolId, id, request);
    }
    @PostMapping("/api/me/credentials")
    public UserResponse ownCredentials(@Valid @RequestBody OwnCredentialsRequest request, jakarta.servlet.http.HttpServletRequest http) {
        var response = service.ownCredentials(request);
        var session = http.getSession(false);
        if (session != null) session.invalidate();
        org.springframework.security.core.context.SecurityContextHolder.clearContext();
        return response;
    }
}
