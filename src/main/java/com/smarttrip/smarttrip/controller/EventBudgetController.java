package com.smarttrip.smarttrip.controller;

import com.smarttrip.smarttrip.dto.response.EventBudgetResponse;
import com.smarttrip.smarttrip.service.EventBudgetService;
import com.smarttrip.smarttrip.service.SchoolAccessService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/schools/{schoolId}/events/{eventId}/budget")
public class EventBudgetController {
    private final EventBudgetService service;
    private final SchoolAccessService access;

    public EventBudgetController(EventBudgetService service, SchoolAccessService access) {
        this.service = service;
        this.access = access;
    }

    @GetMapping
    public EventBudgetResponse get(@PathVariable("schoolId") Long schoolId,
                             @PathVariable("eventId") Long eventId) {
        access.read(schoolId);
        return service.getBudget(schoolId, eventId);
    }
}
