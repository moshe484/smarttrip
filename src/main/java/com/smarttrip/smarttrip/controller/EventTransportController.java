package com.smarttrip.smarttrip.controller;

import com.smarttrip.smarttrip.dto.response.EventTransportResponse;
import com.smarttrip.smarttrip.service.EventTransportService;
import com.smarttrip.smarttrip.service.SchoolAccessService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/schools/{schoolId}/events/{eventId}/transport")
public class EventTransportController {
    private final EventTransportService service;
    private final SchoolAccessService access;

    public EventTransportController(EventTransportService service, SchoolAccessService access) {
        this.service = service;
        this.access = access;
    }

    @GetMapping
    public EventTransportResponse get(@PathVariable("schoolId") Long schoolId,
                             @PathVariable("eventId") Long eventId) {
        access.read(schoolId);
        return service.getTransport(schoolId, eventId);
    }
}
