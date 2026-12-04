package com.smarttrip.smarttrip.controller;

import com.smarttrip.smarttrip.dto.request.*;
import com.smarttrip.smarttrip.dto.response.*;
import com.smarttrip.smarttrip.service.SchoolEventService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
public class SchoolEventController {
    private final SchoolEventService service;

    public SchoolEventController(SchoolEventService service) {
        this.service = service;
    }

    @GetMapping("/api/schools/{schoolId}/events")
    public List<SchoolEventResponse> list(@PathVariable("schoolId") Long schoolId) {
        return service.list(schoolId);
    }

    @GetMapping("/api/schools/{schoolId}/events/{id}")
    public SchoolEventResponse get(@PathVariable("schoolId") Long schoolId, @PathVariable("id") Long id) {
        return service.get(schoolId, id);
    }

    @PostMapping("/api/schools/{schoolId}/events")
    @ResponseStatus(HttpStatus.CREATED)
    public SchoolEventResponse create(@PathVariable("schoolId") Long schoolId, @Valid @RequestBody CreateSchoolEventRequest request) {
        return service.create(schoolId, request);
    }

    @PutMapping("/api/schools/{schoolId}/events/{id}")
    public SchoolEventResponse update(@PathVariable("schoolId") Long schoolId, @PathVariable("id") Long id, @Valid @RequestBody UpdateSchoolEventRequest request) {
        return service.update(schoolId, id, request);
    }
}
