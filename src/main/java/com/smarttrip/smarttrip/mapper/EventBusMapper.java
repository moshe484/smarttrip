package com.smarttrip.smarttrip.mapper;

import com.smarttrip.smarttrip.entity.*;
import com.smarttrip.smarttrip.dto.request.*;
import com.smarttrip.smarttrip.dto.response.EventBusResponse;
import org.springframework.stereotype.Component;

import static com.smarttrip.smarttrip.mapper.MapperSupport.*;

@Component
public class EventBusMapper {

    public EventBus toEntity(CreateEventBusRequest request, School school, SchoolEvent event, Supplier supplier) {
        EventBus entity = new EventBus();
        entity.setSchool(school);
        entity.setEvent(event);
        requireMatchingId(request.supplierId(), supplier);
        entity.setSupplier(supplier);
        entity.setBusNumber(request.busNumber());
        entity.setVehicleNumber(request.vehicleNumber());
        entity.setCapacity(request.capacity());
        entity.setAssignedPassengers(request.assignedPassengers());
        entity.setDriverName(request.driverName());
        entity.setDriverPhone(request.driverPhone());
        entity.setResponsibleTeacher(request.responsibleTeacher());
        entity.setDepartureAt(request.departureAt());
        entity.setReturnAt(request.returnAt());
        entity.setPickupLocation(request.pickupLocation());
        if (request.confirmed() != null) entity.setConfirmed(request.confirmed());
        entity.setNotes(request.notes());
        return entity;
    }

    public void updateEntity(UpdateEventBusRequest request, EventBus entity, Supplier supplier) {
        requireMatchingId(request.supplierId(), supplier);
        entity.setSupplier(supplier);
        entity.setBusNumber(request.busNumber());
        entity.setVehicleNumber(request.vehicleNumber());
        entity.setCapacity(request.capacity());
        entity.setAssignedPassengers(request.assignedPassengers());
        entity.setDriverName(request.driverName());
        entity.setDriverPhone(request.driverPhone());
        entity.setResponsibleTeacher(request.responsibleTeacher());
        entity.setDepartureAt(request.departureAt());
        entity.setReturnAt(request.returnAt());
        entity.setPickupLocation(request.pickupLocation());
        if (request.confirmed() != null) entity.setConfirmed(request.confirmed());
        entity.setNotes(request.notes());
    }

    public EventBusResponse toResponse(EventBus entity) {
        if (entity == null) return null;
        return new EventBusResponse(
            entity.getId(),
            idOf(entity.getSchool()),
            idOf(entity.getEvent()),
            idOf(entity.getSupplier()),
            entity.getBusNumber(),
            entity.getVehicleNumber(),
            entity.getCapacity(),
            entity.getAssignedPassengers(),
            entity.getAvailableSeats(),
            entity.getDriverName(),
            entity.getDriverPhone(),
            entity.getResponsibleTeacher(),
            entity.getDepartureAt(),
            entity.getReturnAt(),
            entity.getPickupLocation(),
            entity.isConfirmed(),
            entity.getNotes(),
            entity.getCreatedAt(),
            entity.getUpdatedAt(),
            entity.getVersion()
        );
    }
}
