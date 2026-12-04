package com.smarttrip.smarttrip.controller;

import com.smarttrip.smarttrip.dto.request.*;
import com.smarttrip.smarttrip.dto.response.*;
import com.smarttrip.smarttrip.service.PriceQuoteService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
public class PriceQuoteController {
    private final PriceQuoteService service;

    public PriceQuoteController(PriceQuoteService service) {
        this.service = service;
    }

    @GetMapping("/api/schools/{schoolId}/events/{eventId}/quotes")
    public List<PriceQuoteResponse> list(@PathVariable("schoolId") Long schoolId, @PathVariable("eventId") Long eventId) {
        return service.list(schoolId, eventId);
    }

    @GetMapping("/api/schools/{schoolId}/quotes/{id}")
    public PriceQuoteResponse get(@PathVariable("schoolId") Long schoolId, @PathVariable("id") Long id) {
        return service.get(schoolId, id);
    }

    @PostMapping("/api/schools/{schoolId}/events/{eventId}/quotes")
    @ResponseStatus(HttpStatus.CREATED)
    public PriceQuoteResponse create(@PathVariable("schoolId") Long schoolId, @PathVariable("eventId") Long eventId, @Valid @RequestBody CreatePriceQuoteRequest request) {
        return service.create(schoolId, eventId, request);
    }

    @PutMapping("/api/schools/{schoolId}/quotes/{id}")
    public PriceQuoteResponse update(@PathVariable("schoolId") Long schoolId, @PathVariable("id") Long id, @Valid @RequestBody UpdatePriceQuoteRequest request) {
        return service.update(schoolId, id, request);
    }
}
