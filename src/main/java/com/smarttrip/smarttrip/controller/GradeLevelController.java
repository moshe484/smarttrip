package com.smarttrip.smarttrip.controller;

import com.smarttrip.smarttrip.dto.request.*;
import com.smarttrip.smarttrip.dto.response.*;
import com.smarttrip.smarttrip.service.GradeLevelService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
public class GradeLevelController {
    private final GradeLevelService service;

    public GradeLevelController(GradeLevelService service) {
        this.service = service;
    }

    @GetMapping("/api/schools/{schoolId}/grades")
    public List<GradeLevelResponse> list(@PathVariable("schoolId") Long schoolId) {
        return service.list(schoolId);
    }

    @GetMapping("/api/schools/{schoolId}/grades/{id}")
    public GradeLevelResponse get(@PathVariable("schoolId") Long schoolId, @PathVariable("id") Long id) {
        return service.get(schoolId, id);
    }

    @PostMapping("/api/schools/{schoolId}/grades")
    @ResponseStatus(HttpStatus.CREATED)
    public GradeLevelResponse create(@PathVariable("schoolId") Long schoolId, @Valid @RequestBody CreateGradeLevelRequest request) {
        return service.create(schoolId, request);
    }

    @PutMapping("/api/schools/{schoolId}/grades/{id}")
    public GradeLevelResponse update(@PathVariable("schoolId") Long schoolId, @PathVariable("id") Long id, @Valid @RequestBody UpdateGradeLevelRequest request) {
        return service.update(schoolId, id, request);
    }
}
