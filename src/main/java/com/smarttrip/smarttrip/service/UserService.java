package com.smarttrip.smarttrip.service;

import com.smarttrip.smarttrip.entity.*;
import com.smarttrip.smarttrip.enums.*;
import com.smarttrip.smarttrip.repository.*;
import com.smarttrip.smarttrip.mapper.*;
import com.smarttrip.smarttrip.dto.request.*;
import com.smarttrip.smarttrip.dto.response.*;
import com.smarttrip.smarttrip.exception.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import jakarta.validation.Validator;
import java.util.*;
import java.time.*;
import java.math.BigDecimal;

@Service
@Transactional
public class UserService {
    private final SchoolAccessService access;
    private final AppUserRepository repo;
    private final SchoolLicenseRepository licenses;
    private final UserMapper mapper;
    private final PasswordEncoder encoder;

    public UserService(SchoolAccessService access, AppUserRepository repo, SchoolLicenseRepository licenses, UserMapper mapper, PasswordEncoder encoder) {
        this.access = access;
        this.repo = repo;
        this.licenses = licenses;
        this.mapper = mapper;
        this.encoder = encoder;
    }

    private void limit(Long schoolId) {
        var l=licenses.findValidLicenses(schoolId,LicenseStatus.ACTIVE,Instant.now());
        access.check(!l.isEmpty() && repo.countBySchool_IdAndEnabledTrue(schoolId)<l.getFirst().getMaxUsers(), "מגבלת משתמשים או רישיון לא פעיל");
    }
    private void role(Role role) { access.check(role!=Role.SUPER_ADMIN,"לא ניתן להעניק הרשאת מנהל ראשי"); }
    public UserResponse create(Long schoolId, CreateUserRequest request) {
        var school=access.write(schoolId,Role.SCHOOL_ADMIN); access.validate(request); role(request.role());
        access.check(!repo.existsByUsername(request.username()),"שם משתמש קיים");
        if(request.enabled()) limit(schoolId);
        return mapper.toResponse(repo.saveAndFlush(mapper.toEntity(request,school,encoder.encode(request.password()))));
    }
    public UserResponse update(Long schoolId, Long id, UpdateUserRequest request) {
        access.write(schoolId,Role.SCHOOL_ADMIN); access.validate(request); role(request.role());
        var e=access.require(repo.findByIdAndSchool_Id(id,schoolId));
        access.check(!Objects.equals(access.actor().getId(),id),"אין לשנות הרשאות או פרטים עצמיים כאן");
        access.check(!repo.existsByUsernameAndIdNot(request.username(),id),"שם משתמש קיים");
        if(request.enabled() && !e.isEnabled()) limit(schoolId);
        mapper.updateEntity(request,e); return mapper.toResponse(repo.saveAndFlush(e));
    }
    public UserResponse changePassword(ChangePasswordRequest request) {
        access.validate(request); var e=access.actor();
        access.check(encoder.matches(request.currentPassword(),e.getPasswordHash()),"סיסמה נוכחית שגויה");
        e.setPasswordHash(encoder.encode(request.newPassword())); e.setMustChangePassword(false);
        return mapper.toResponse(repo.saveAndFlush(e));
    }
    public UserResponse get(Long schoolId, Long id) { access.read(schoolId); return mapper.toResponse(access.require(repo.findByIdAndSchool_Id(id,schoolId))); }
    public List<UserResponse> list(Long schoolId) { access.read(schoolId); return repo.findBySchool_IdOrderByFullNameAsc(schoolId).stream().map(mapper::toResponse).toList(); }

    public UserResponse resetCredentials(Long schoolId, Long id, ResetCredentialsRequest request) {
        access.write(schoolId, Role.SCHOOL_ADMIN);
        access.validate(request);
        var actor = access.readyActor();
        var target = access.require(repo.findByIdAndSchool_Id(id, schoolId));
        access.check(!Objects.equals(actor.getId(), id) && target.getRole() != Role.SUPER_ADMIN, "יש להשתמש במסך החשבון האישי");
        rename(target, request.username());
        if (request.newPassword() != null) {
            access.check(!request.newPassword().isBlank(), "סיסמה אינה יכולה להיות ריקה");
            target.setPasswordHash(encoder.encode(request.newPassword()));
            target.setMustChangePassword(true);
        }
        return mapper.toResponse(repo.saveAndFlush(target));
    }
    public UserResponse ownCredentials(OwnCredentialsRequest request) {
        access.validate(request);
        var target = access.readyActor();
        access.check(encoder.matches(request.currentPassword(), target.getPasswordHash()), "סיסמה נוכחית שגויה");
        rename(target, request.username());
        if (request.newPassword() != null) {
            access.check(!request.newPassword().isBlank(), "סיסמה אינה יכולה להיות ריקה");
            target.setPasswordHash(encoder.encode(request.newPassword()));
        }
        return mapper.toResponse(repo.saveAndFlush(target));
    }
    private void rename(AppUser target, String username) {
        String name = username.strip();
        access.check(!name.isBlank(), "שם משתמש חובה");
        access.check(!repo.existsByUsernameAndIdNot(name, target.getId()), "שם משתמש קיים");
        target.setUsername(name);
    }
}
