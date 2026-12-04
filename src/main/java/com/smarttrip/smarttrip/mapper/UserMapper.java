package com.smarttrip.smarttrip.mapper;

import com.smarttrip.smarttrip.entity.*;
import com.smarttrip.smarttrip.dto.request.*;
import com.smarttrip.smarttrip.dto.response.UserResponse;
import org.springframework.stereotype.Component;

import static com.smarttrip.smarttrip.mapper.MapperSupport.*;

@Component
public class UserMapper {

    public AppUser toEntity(CreateUserRequest request, School school, String passwordHash) {
        AppUser entity = new AppUser();
        entity.setSchool(school);
        entity.setUsername(request.username());
        entity.setFullName(request.fullName());
        entity.setEmail(request.email());
        entity.setPhone(request.phone());
        entity.setRole(request.role());
        if (request.enabled() != null) entity.setEnabled(request.enabled());
        entity.setPasswordHash(java.util.Objects.requireNonNull(passwordHash));
        entity.setMustChangePassword(true);
        return entity;
    }

    public void updateEntity(UpdateUserRequest request, AppUser entity) {
        entity.setUsername(request.username());
        entity.setFullName(request.fullName());
        entity.setEmail(request.email());
        entity.setPhone(request.phone());
        entity.setRole(request.role());
        if (request.enabled() != null) entity.setEnabled(request.enabled());
    }

    public UserResponse toResponse(AppUser entity) {
        if (entity == null) return null;
        return new UserResponse(
            entity.getId(),
            idOf(entity.getSchool()),
            entity.getUsername(),
            entity.getFullName(),
            entity.getEmail(),
            entity.getPhone(),
            entity.getRole(),
            entity.isEnabled(),
            entity.isMustChangePassword(),
            entity.getCreatedAt(),
            entity.getUpdatedAt(),
            entity.getVersion()
        );
    }
}
