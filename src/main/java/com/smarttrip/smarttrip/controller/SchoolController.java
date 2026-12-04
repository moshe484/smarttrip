package com.smarttrip.smarttrip.controller;

import com.smarttrip.smarttrip.dto.request.*;
import com.smarttrip.smarttrip.dto.response.*;
import com.smarttrip.smarttrip.service.SchoolService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
public class SchoolController {
    private final SchoolService service;

    public SchoolController(SchoolService service) {
        this.service = service;
    }

    @GetMapping("/api/schools")
    public List<SchoolResponse> list() {
        return service.list();
    }

    @GetMapping("/api/schools/{id}")
    public SchoolResponse get(@PathVariable("id") Long id) {
        return service.get(id);
    }

    @PostMapping("/api/schools")
    @ResponseStatus(HttpStatus.CREATED)
    public SchoolResponse create(@Valid @RequestBody CreateSchoolRequest request) {
        return service.create(request);
    }

    @PutMapping("/api/schools/{id}")
    public SchoolResponse update(@PathVariable("id") Long id, @Valid @RequestBody UpdateSchoolRequest request) {
        return service.update(id, request);
    }
}
