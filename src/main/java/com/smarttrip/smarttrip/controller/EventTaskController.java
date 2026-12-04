package com.smarttrip.smarttrip.controller;

import com.smarttrip.smarttrip.dto.request.*;
import com.smarttrip.smarttrip.dto.response.*;
import com.smarttrip.smarttrip.service.EventTaskService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
public class EventTaskController {
    private final EventTaskService service;

    public EventTaskController(EventTaskService service) {
        this.service = service;
    }

    @GetMapping("/api/schools/{schoolId}/events/{eventId}/tasks")
    public List<EventTaskResponse> list(@PathVariable("schoolId") Long schoolId, @PathVariable("eventId") Long eventId) {
        return service.list(schoolId, eventId);
    }

    @GetMapping("/api/schools/{schoolId}/tasks/{id}")
    public EventTaskResponse get(@PathVariable("schoolId") Long schoolId, @PathVariable("id") Long id) {
        return service.get(schoolId, id);
    }

    @PostMapping("/api/schools/{schoolId}/events/{eventId}/tasks")
    @ResponseStatus(HttpStatus.CREATED)
    public EventTaskResponse create(@PathVariable("schoolId") Long schoolId, @PathVariable("eventId") Long eventId, @Valid @RequestBody CreateEventTaskRequest request) {
        return service.create(schoolId, eventId, request);
    }

    @PutMapping("/api/schools/{schoolId}/tasks/{id}")
    public EventTaskResponse update(@PathVariable("schoolId") Long schoolId, @PathVariable("id") Long id, @Valid @RequestBody UpdateEventTaskRequest request) {
        return service.update(schoolId, id, request);
    }
}
