package com.smarttrip.smarttrip.controller;

import com.smarttrip.smarttrip.dto.request.*;
import com.smarttrip.smarttrip.dto.response.*;
import com.smarttrip.smarttrip.service.EventParticipantService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
public class EventParticipantController {
    private final EventParticipantService service;

    public EventParticipantController(EventParticipantService service) {
        this.service = service;
    }

    @GetMapping("/api/schools/{schoolId}/events/{eventId}/participants")
    public List<EventParticipantResponse> list(@PathVariable("schoolId") Long schoolId, @PathVariable("eventId") Long eventId) {
        return service.list(schoolId, eventId);
    }

    @GetMapping("/api/schools/{schoolId}/participants/{id}")
    public EventParticipantResponse get(@PathVariable("schoolId") Long schoolId, @PathVariable("id") Long id) {
        return service.get(schoolId, id);
    }

    @PostMapping("/api/schools/{schoolId}/events/{eventId}/participants")
    @ResponseStatus(HttpStatus.CREATED)
    public EventParticipantResponse create(@PathVariable("schoolId") Long schoolId, @PathVariable("eventId") Long eventId, @Valid @RequestBody CreateEventParticipantRequest request) {
        return service.create(schoolId, eventId, request);
    }

    @PutMapping("/api/schools/{schoolId}/participants/{id}")
    public EventParticipantResponse update(@PathVariable("schoolId") Long schoolId, @PathVariable("id") Long id, @Valid @RequestBody UpdateEventParticipantRequest request) {
        return service.update(schoolId, id, request);
    }
}
