package com.smarttrip.smarttrip.controller;

import com.smarttrip.smarttrip.dto.request.*;
import com.smarttrip.smarttrip.dto.response.*;
import com.smarttrip.smarttrip.service.EventExpenseService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
public class EventExpenseController {
    private final EventExpenseService service;

    public EventExpenseController(EventExpenseService service) {
        this.service = service;
    }

    @GetMapping("/api/schools/{schoolId}/events/{eventId}/expenses")
    public List<EventExpenseResponse> list(@PathVariable("schoolId") Long schoolId, @PathVariable("eventId") Long eventId) {
        return service.list(schoolId, eventId);
    }

    @GetMapping("/api/schools/{schoolId}/expenses/{id}")
    public EventExpenseResponse get(@PathVariable("schoolId") Long schoolId, @PathVariable("id") Long id) {
        return service.get(schoolId, id);
    }

    @PostMapping("/api/schools/{schoolId}/events/{eventId}/expenses")
    @ResponseStatus(HttpStatus.CREATED)
    public EventExpenseResponse create(@PathVariable("schoolId") Long schoolId, @PathVariable("eventId") Long eventId, @Valid @RequestBody CreateEventExpenseRequest request) {
        return service.create(schoolId, eventId, request);
    }

    @PutMapping("/api/schools/{schoolId}/expenses/{id}")
    public EventExpenseResponse update(@PathVariable("schoolId") Long schoolId, @PathVariable("id") Long id, @Valid @RequestBody UpdateEventExpenseRequest request) {
        return service.update(schoolId, id, request);
    }

    @PostMapping("/api/schools/{schoolId}/expenses/{id}/approve")
    public EventExpenseResponse approve(@PathVariable("schoolId") Long schoolId, @PathVariable("id") Long id) {
        return service.approve(schoolId, id);
    }

    @PostMapping("/api/schools/{schoolId}/expenses/{id}/cancel")
    public EventExpenseResponse cancel(@PathVariable("schoolId") Long schoolId, @PathVariable("id") Long id) {
        return service.cancel(schoolId, id);
    }
}
