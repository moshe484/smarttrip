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
public class ClassRoomService {
    private final SchoolAccessService access;
    private final ClassRoomRepository repo;
    private final ClassRoomMapper mapper;
    private final GradeLevelRepository gradeLevelRepo;

    public ClassRoomService(SchoolAccessService access, ClassRoomRepository repo, ClassRoomMapper mapper, GradeLevelRepository gradeLevelRepo) {
        this.access = access;
        this.repo = repo;
        this.mapper = mapper;
        this.gradeLevelRepo = gradeLevelRepo;
    }

    public ClassRoomResponse create(Long schoolId, CreateClassRoomRequest request) {
        School school = access.write(schoolId, Role.SCHOOL_ADMIN);
        access.validate(request);
        
        GradeLevel gradeLevel = request.gradeLevelId() == null ? null : access.require(gradeLevelRepo.findByIdAndSchool_Id(request.gradeLevelId(),schoolId));
        
        access.check(!repo.existsBySchool_IdAndGradeLevel_IdAndClassNumber(schoolId, gradeLevel.getId(), request.classNumber()), "כיתה קיימת");
        var entity = mapper.toEntity(request, school, gradeLevel);
        
        return mapper.toResponse(repo.saveAndFlush(entity));
    }
    public ClassRoomResponse update(Long schoolId, Long id, UpdateClassRoomRequest request) {
        access.write(schoolId, Role.SCHOOL_ADMIN);
        access.validate(request);
        var entity = access.require(repo.findByIdAndSchool_Id(id,schoolId));
        GradeLevel gradeLevel = request.gradeLevelId() == null ? null : access.require(gradeLevelRepo.findByIdAndSchool_Id(request.gradeLevelId(),schoolId));
        access.check(!repo.existsBySchool_IdAndGradeLevel_IdAndClassNumberAndIdNot(schoolId, gradeLevel.getId(), request.classNumber(), id), "כיתה קיימת");
        mapper.updateEntity(request, entity, gradeLevel);
        
        return mapper.toResponse(repo.saveAndFlush(entity));
    }
    public ClassRoomResponse get(Long schoolId, Long id) {
        access.read(schoolId);
        return mapper.toResponse(access.require(repo.findByIdAndSchool_Id(id,schoolId)));
    }
    public List<ClassRoomResponse> list(Long schoolId) {
        access.read(schoolId);
        
        return repo.findBySchool_IdOrderByNameAsc(schoolId).stream().map(mapper::toResponse).toList();
    }

}
