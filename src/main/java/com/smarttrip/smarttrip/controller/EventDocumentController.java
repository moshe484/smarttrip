package com.smarttrip.smarttrip.controller;

import com.smarttrip.smarttrip.dto.request.*;
import com.smarttrip.smarttrip.dto.response.*;
import com.smarttrip.smarttrip.service.EventDocumentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
public class EventDocumentController {
    private final EventDocumentService service;

    public EventDocumentController(EventDocumentService service) {
        this.service = service;
    }

    @GetMapping("/api/schools/{schoolId}/events/{eventId}/documents")
    public List<EventDocumentResponse> list(@PathVariable("schoolId") Long schoolId, @PathVariable("eventId") Long eventId) {
        return service.list(schoolId, eventId);
    }

    @GetMapping("/api/schools/{schoolId}/documents/{id}")
    public EventDocumentResponse get(@PathVariable("schoolId") Long schoolId, @PathVariable("id") Long id) {
        return service.get(schoolId, id);
    }

    @PutMapping("/api/schools/{schoolId}/documents/{id}")
    public EventDocumentResponse update(@PathVariable("schoolId") Long schoolId, @PathVariable("id") Long id, @Valid @RequestBody UpdateEventDocumentRequest request) {
        return service.update(schoolId, id, request);
    }
}
