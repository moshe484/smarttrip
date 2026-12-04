package com.smarttrip.smarttrip.mapper;

import com.smarttrip.smarttrip.entity.*;
import com.smarttrip.smarttrip.dto.request.*;
import com.smarttrip.smarttrip.dto.response.EventTaskResponse;
import org.springframework.stereotype.Component;

import static com.smarttrip.smarttrip.mapper.MapperSupport.*;

@Component
public class EventTaskMapper {

    public EventTask toEntity(CreateEventTaskRequest request, School school, SchoolEvent event, AppUser assignedTo) {
        EventTask entity = new EventTask();
        entity.setSchool(school);
        entity.setEvent(event);
        requireMatchingId(request.assignedToId(), assignedTo);
        entity.setAssignedTo(assignedTo);
        entity.setTitle(request.title());
        entity.setDescription(request.description());
        entity.setStatus(request.status());
        entity.setPriority(request.priority());
        entity.setDueAt(request.dueAt());
        entity.setReminderAt(request.reminderAt());
        entity.setNotes(request.notes());
        return entity;
    }

    public void updateEntity(UpdateEventTaskRequest request, EventTask entity, AppUser assignedTo) {
        requireMatchingId(request.assignedToId(), assignedTo);
        entity.setAssignedTo(assignedTo);
        entity.setTitle(request.title());
        entity.setDescription(request.description());
        entity.setStatus(request.status());
        entity.setPriority(request.priority());
        entity.setDueAt(request.dueAt());
        entity.setReminderAt(request.reminderAt());
        entity.setNotes(request.notes());
    }

    public EventTaskResponse toResponse(EventTask entity) {
        if (entity == null) return null;
        return new EventTaskResponse(
            entity.getId(),
            idOf(entity.getSchool()),
            idOf(entity.getEvent()),
            entity.getTitle(),
            entity.getDescription(),
            idOf(entity.getAssignedTo()),
            entity.getStatus(),
            entity.getPriority(),
            entity.getDueAt(),
            entity.getReminderAt(),
            entity.getCompletedAt(),
            entity.getNotes(),
            entity.getCreatedAt(),
            entity.getUpdatedAt(),
            entity.getVersion()
        );
    }
}
