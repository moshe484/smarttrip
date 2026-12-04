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
public class SchoolService {
    private final SchoolAccessService access;
    private final SchoolRepository repo;
    private final SchoolMapper mapper;

    public SchoolService(SchoolAccessService access, SchoolRepository repo, SchoolMapper mapper) {
        this.access = access;
        this.repo = repo;
        this.mapper = mapper;
    }

    public SchoolResponse create(CreateSchoolRequest request) {
        access.superAdmin(); access.validate(request);
        access.check(!repo.existsBySchoolCode(request.schoolCode()), "קוד מוסד קיים");
        return mapper.toResponse(repo.saveAndFlush(mapper.toEntity(request)));
    }
    public SchoolResponse update(Long id, UpdateSchoolRequest request) {
        access.superAdmin(); var e=access.write(id); access.validate(request);
        access.check(!repo.existsBySchoolCodeAndIdNot(request.schoolCode(),id), "קוד מוסד קיים");
        mapper.updateEntity(request,e); return mapper.toResponse(repo.saveAndFlush(e));
    }
    public SchoolResponse get(Long id) { return mapper.toResponse(access.read(id)); }
    public List<SchoolResponse> list() { access.superAdmin(); return repo.findAllByOrderByNameAsc().stream().map(mapper::toResponse).toList(); }

}
