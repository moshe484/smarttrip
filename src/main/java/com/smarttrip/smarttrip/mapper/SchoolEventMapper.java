package com.smarttrip.smarttrip.mapper;

import com.smarttrip.smarttrip.entity.*;
import com.smarttrip.smarttrip.dto.request.*;
import com.smarttrip.smarttrip.dto.response.SchoolEventResponse;
import org.springframework.stereotype.Component;

import static com.smarttrip.smarttrip.mapper.MapperSupport.*;

@Component
public class SchoolEventMapper {

    public SchoolEvent toEntity(CreateSchoolEventRequest request, School school, AppUser createdBy, AppUser coordinator) {
        SchoolEvent entity = new SchoolEvent();
        entity.setSchool(school);
        entity.setCreatedBy(createdBy);
        requireMatchingId(request.coordinatorId(), coordinator);
        entity.setCoordinator(coordinator);
        entity.setTitle(request.title());
        entity.setEventType(request.eventType());
        entity.setStatus(request.status());
        entity.setDescription(request.description());
        entity.setDestination(request.destination());
        entity.setStartAt(request.startAt());
        entity.setEndAt(request.endAt());
        entity.setDepartureLocation(request.departureLocation());
        entity.setReturnLocation(request.returnLocation());
        entity.setApprovedBudget(request.approvedBudget());
        entity.setItinerary(request.itinerary());
        entity.setNotes(request.notes());
        return entity;
    }

    public void updateEntity(UpdateSchoolEventRequest request, SchoolEvent entity, AppUser coordinator) {
        requireMatchingId(request.coordinatorId(), coordinator);
        entity.setCoordinator(coordinator);
        entity.setTitle(request.title());
        entity.setEventType(request.eventType());
        entity.setStatus(request.status());
        entity.setDescription(request.description());
        entity.setDestination(request.destination());
        entity.setStartAt(request.startAt());
        entity.setEndAt(request.endAt());
        entity.setDepartureLocation(request.departureLocation());
        entity.setReturnLocation(request.returnLocation());
        entity.setApprovedBudget(request.approvedBudget());
        entity.setItinerary(request.itinerary());
        entity.setNotes(request.notes());
    }

    public SchoolEventResponse toResponse(SchoolEvent entity) {
        if (entity == null) return null;
        return new SchoolEventResponse(
            entity.getId(),
            idOf(entity.getSchool()),
            entity.getTitle(),
            entity.getEventType(),
            entity.getStatus(),
            entity.getDescription(),
            entity.getDestination(),
            entity.getStartAt(),
            entity.getEndAt(),
            entity.getDepartureLocation(),
            entity.getReturnLocation(),
            idOf(entity.getCoordinator()),
            idOf(entity.getCreatedBy()),
            entity.getApprovedBudget(),
            entity.getItinerary(),
            entity.getNotes(),
            entity.getCreatedAt(),
            entity.getUpdatedAt(),
            entity.getVersion()
        );
    }
}
