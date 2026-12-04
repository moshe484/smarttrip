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
public class SchoolLicenseService {
    private final SchoolAccessService access;
    private final SchoolLicenseRepository repo;
    private final SchoolLicenseMapper mapper;
    private final AppUserRepository users;

    public SchoolLicenseService(SchoolAccessService access, SchoolLicenseRepository repo, SchoolLicenseMapper mapper, AppUserRepository users) {
        this.access = access;
        this.repo = repo;
        this.mapper = mapper;
        this.users = users;
    }

    public SchoolLicenseResponse create(Long schoolId, CreateSchoolLicenseRequest request) {
        access.superAdmin(); School school = access.write(schoolId);
        access.validate(request);
        

        
        access.check(request.maxUsers() >= users.countBySchool_IdAndEnabledTrue(schoolId), "מגבלת משתמשים נמוכה ממספר הפעילים"); access.check(repo.findBySchool_IdOrderByStartAtDesc(schoolId).stream().noneMatch(l -> l.getStatus()==LicenseStatus.ACTIVE && request.status()==LicenseStatus.ACTIVE && l.getStartAt().isBefore(request.endAt()) && l.getEndAt().isAfter(request.startAt())), "רישיון חופף");
        var entity = mapper.toEntity(request, school);
        
        return mapper.toResponse(repo.saveAndFlush(entity));
    }
    public SchoolLicenseResponse update(Long schoolId, Long id, UpdateSchoolLicenseRequest request) {
        access.superAdmin(); access.write(schoolId);
        access.validate(request);
        var entity = access.require(repo.findByIdAndSchool_Id(id,schoolId));

        access.check(request.maxUsers() >= users.countBySchool_IdAndEnabledTrue(schoolId), "מגבלת משתמשים נמוכה ממספר הפעילים"); access.check(repo.findBySchool_IdOrderByStartAtDesc(schoolId).stream().noneMatch(l -> !Objects.equals(l.getId(),id) && l.getStatus()==LicenseStatus.ACTIVE && request.status()==LicenseStatus.ACTIVE && l.getStartAt().isBefore(request.endAt()) && l.getEndAt().isAfter(request.startAt())), "רישיון חופף");
        mapper.updateEntity(request, entity);
        
        return mapper.toResponse(repo.saveAndFlush(entity));
    }
    public SchoolLicenseResponse get(Long schoolId, Long id) {
        access.read(schoolId);
        return mapper.toResponse(access.require(repo.findByIdAndSchool_Id(id,schoolId)));
    }
    public List<SchoolLicenseResponse> list(Long schoolId) {
        access.read(schoolId);
        
        return repo.findBySchool_IdOrderByStartAtDesc(schoolId).stream().map(mapper::toResponse).toList();
    }

}
