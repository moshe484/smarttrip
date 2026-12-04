package com.smarttrip.smarttrip.controller;

import com.smarttrip.smarttrip.dto.request.*;
import com.smarttrip.smarttrip.dto.response.*;
import com.smarttrip.smarttrip.service.EventBusService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
public class EventBusController {
    private final EventBusService service;

    public EventBusController(EventBusService service) {
        this.service = service;
    }

    @GetMapping("/api/schools/{schoolId}/events/{eventId}/buses")
    public List<EventBusResponse> list(@PathVariable("schoolId") Long schoolId, @PathVariable("eventId") Long eventId) {
        return service.list(schoolId, eventId);
    }

    @GetMapping("/api/schools/{schoolId}/buses/{id}")
    public EventBusResponse get(@PathVariable("schoolId") Long schoolId, @PathVariable("id") Long id) {
        return service.get(schoolId, id);
    }

    @PostMapping("/api/schools/{schoolId}/events/{eventId}/buses")
    @ResponseStatus(HttpStatus.CREATED)
    public EventBusResponse create(@PathVariable("schoolId") Long schoolId, @PathVariable("eventId") Long eventId, @Valid @RequestBody CreateEventBusRequest request) {
        return service.create(schoolId, eventId, request);
    }

    @PutMapping("/api/schools/{schoolId}/buses/{id}")
    public EventBusResponse update(@PathVariable("schoolId") Long schoolId, @PathVariable("id") Long id, @Valid @RequestBody UpdateEventBusRequest request) {
        return service.update(schoolId, id, request);
    }
}
