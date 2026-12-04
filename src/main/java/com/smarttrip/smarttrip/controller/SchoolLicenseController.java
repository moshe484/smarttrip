package com.smarttrip.smarttrip.controller;

import com.smarttrip.smarttrip.dto.request.*;
import com.smarttrip.smarttrip.dto.response.*;
import com.smarttrip.smarttrip.service.SchoolLicenseService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
public class SchoolLicenseController {
    private final SchoolLicenseService service;

    public SchoolLicenseController(SchoolLicenseService service) {
        this.service = service;
    }

    @GetMapping("/api/schools/{schoolId}/licenses")
    public List<SchoolLicenseResponse> list(@PathVariable("schoolId") Long schoolId) {
        return service.list(schoolId);
    }

    @GetMapping("/api/schools/{schoolId}/licenses/{id}")
    public SchoolLicenseResponse get(@PathVariable("schoolId") Long schoolId, @PathVariable("id") Long id) {
        return service.get(schoolId, id);
    }

    @PostMapping("/api/schools/{schoolId}/licenses")
    @ResponseStatus(HttpStatus.CREATED)
    public SchoolLicenseResponse create(@PathVariable("schoolId") Long schoolId, @Valid @RequestBody CreateSchoolLicenseRequest request) {
        return service.create(schoolId, request);
    }

    @PutMapping("/api/schools/{schoolId}/licenses/{id}")
    public SchoolLicenseResponse update(@PathVariable("schoolId") Long schoolId, @PathVariable("id") Long id, @Valid @RequestBody UpdateSchoolLicenseRequest request) {
        return service.update(schoolId, id, request);
    }
}
