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
public class SchoolAccessService {
    private final AppUserRepository users;
    private final SchoolRepository schools;
    private final SchoolLicenseRepository licenses;
    private final EntityManager em;
    private final Validator validator;

    public SchoolAccessService(AppUserRepository users, SchoolRepository schools, SchoolLicenseRepository licenses, EntityManager em, Validator validator) {
        this.users = users;
        this.schools = schools;
        this.licenses = licenses;
        this.em = em;
        this.validator = validator;
    }

    public AppUser actor() {
        var a = SecurityContextHolder.getContext().getAuthentication();
        if (a == null || !a.isAuthenticated() || a instanceof AnonymousAuthenticationToken)
            throw new ForbiddenException("נדרשת התחברות");
        var u = users.findByUsernameWithSchool(a.getName()).orElseThrow(() -> new ForbiddenException("משתמש לא נמצא"));
        if (!(a.getPrincipal() instanceof com.smarttrip.smarttrip.security.SmartTripPrincipal p) || !p.matches(u)) throw new ForbiddenException("יש להתחבר מחדש");
        if (!u.isEnabled()) throw new ForbiddenException("משתמש חסום");
        return u;
    }
    public AppUser readyActor() {
        var u = actor();
        if (u.isMustChangePassword()) throw new ForbiddenException("נדרש שינוי סיסמה");
        return u;
    }
    public void superAdmin() {
        if (readyActor().getRole() != Role.SUPER_ADMIN) throw new ForbiddenException("אין הרשאה");
    }
    public School read(Long schoolId) {
        var u = readyActor();
        if (u.getRole() != Role.SUPER_ADMIN && !Objects.equals(u.getSchool().getId(), schoolId))
            throw new ForbiddenException("אין הרשאה לבית הספר");
        var s = schools.findById(schoolId).orElseThrow(() -> new ResourceNotFoundException("בית ספר לא נמצא"));
        if (u.getRole() != Role.SUPER_ADMIN && (!s.isActive() || licenses.findValidLicenses(schoolId, LicenseStatus.ACTIVE, Instant.now()).isEmpty()))
            throw new ForbiddenException("בית הספר או הרישיון אינם פעילים");
        return s;
    }
    public School write(Long schoolId, Role... roles) {
        var s = read(schoolId);
        var role = readyActor().getRole();
        if (role != Role.SUPER_ADMIN && !Arrays.asList(roles).contains(role)) throw new ForbiddenException("אין הרשאת עריכה");
        // Serialize all mutations for this school, including financial operations.
        em.lock(s, LockModeType.PESSIMISTIC_WRITE);
        em.refresh(s);
        read(schoolId);
        return s;
    }
    public void validate(Object request) {
        if (request == null) throw new BusinessException("בקשה חסרה");
        var errors = validator.validate(request);
        if (!errors.isEmpty()) throw new BusinessException(errors.iterator().next().getMessage());
    }
    public <T extends BaseEntity> T require(Optional<T> value) {
        return value.orElseThrow(() -> new ResourceNotFoundException("הרשומה לא נמצאה"));
    }
    public void check(boolean condition, String message) {
        if (!condition) throw new BusinessException(message);
    }

}
