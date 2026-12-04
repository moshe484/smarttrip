package com.smarttrip.smarttrip.mapper;

import com.smarttrip.smarttrip.entity.*;
import com.smarttrip.smarttrip.dto.request.*;
import com.smarttrip.smarttrip.dto.response.EventParticipantResponse;
import org.springframework.stereotype.Component;

import static com.smarttrip.smarttrip.mapper.MapperSupport.*;

@Component
public class EventParticipantMapper {

    public EventParticipant toEntity(CreateEventParticipantRequest request, School school, SchoolEvent event, ClassRoom classRoom) {
        EventParticipant entity = new EventParticipant();
        entity.setSchool(school);
        entity.setEvent(event);
        requireMatchingId(request.classRoomId(), classRoom);
        entity.setClassRoom(classRoom);
        entity.setPlannedStudents(request.plannedStudents());
        entity.setConfirmedStudents(request.confirmedStudents());
        entity.setTeacherCount(request.teacherCount());
        entity.setParentEscortCount(request.parentEscortCount());
        entity.setNotes(request.notes());
        return entity;
    }

    public void updateEntity(UpdateEventParticipantRequest request, EventParticipant entity, ClassRoom classRoom) {
        requireMatchingId(request.classRoomId(), classRoom);
        entity.setClassRoom(classRoom);
        entity.setPlannedStudents(request.plannedStudents());
        entity.setConfirmedStudents(request.confirmedStudents());
        entity.setTeacherCount(request.teacherCount());
        entity.setParentEscortCount(request.parentEscortCount());
        entity.setNotes(request.notes());
    }

    public EventParticipantResponse toResponse(EventParticipant entity) {
        if (entity == null) return null;
        return new EventParticipantResponse(
            entity.getId(),
            idOf(entity.getSchool()),
            idOf(entity.getEvent()),
            idOf(entity.getClassRoom()),
            entity.getPlannedStudents(),
            entity.getConfirmedStudents(),
            entity.getTeacherCount(),
            entity.getParentEscortCount(),
            entity.getTotalParticipants(),
            entity.getNotes(),
            entity.getCreatedAt(),
            entity.getUpdatedAt(),
            entity.getVersion()
        );
    }
}
