package com.smarttrip.smarttrip.mapper;

import com.smarttrip.smarttrip.entity.*;
import com.smarttrip.smarttrip.dto.request.*;
import com.smarttrip.smarttrip.dto.response.ClassRoomResponse;
import org.springframework.stereotype.Component;

import static com.smarttrip.smarttrip.mapper.MapperSupport.*;

@Component
public class ClassRoomMapper {

    public ClassRoom toEntity(CreateClassRoomRequest request, School school, GradeLevel gradeLevel) {
        ClassRoom entity = new ClassRoom();
        entity.setSchool(school);
        requireMatchingId(request.gradeLevelId(), gradeLevel);
        entity.setGradeLevel(gradeLevel);
        entity.setClassNumber(request.classNumber());
        entity.setName(request.name());
        entity.setTeacherName(request.teacherName());
        entity.setStudentCount(request.studentCount());
        if (request.active() != null) entity.setActive(request.active());
        return entity;
    }

    public void updateEntity(UpdateClassRoomRequest request, ClassRoom entity, GradeLevel gradeLevel) {
        requireMatchingId(request.gradeLevelId(), gradeLevel);
        entity.setGradeLevel(gradeLevel);
        entity.setClassNumber(request.classNumber());
        entity.setName(request.name());
        entity.setTeacherName(request.teacherName());
        entity.setStudentCount(request.studentCount());
        if (request.active() != null) entity.setActive(request.active());
    }

    public ClassRoomResponse toResponse(ClassRoom entity) {
        if (entity == null) return null;
        return new ClassRoomResponse(
            entity.getId(),
            idOf(entity.getSchool()),
            idOf(entity.getGradeLevel()),
            entity.getClassNumber(),
            entity.getName(),
            entity.getTeacherName(),
            entity.getStudentCount(),
            entity.isActive(),
            entity.getCreatedAt(),
            entity.getUpdatedAt(),
            entity.getVersion()
        );
    }
}
