package com.smarttrip.smarttrip.controller;

import com.smarttrip.smarttrip.dto.request.*;
import com.smarttrip.smarttrip.dto.response.*;
import com.smarttrip.smarttrip.service.SupplierService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
public class SupplierController {
    private final SupplierService service;

    public SupplierController(SupplierService service) {
        this.service = service;
    }

    @GetMapping("/api/schools/{schoolId}/suppliers")
    public List<SupplierResponse> list(@PathVariable("schoolId") Long schoolId) {
        return service.list(schoolId);
    }

    @GetMapping("/api/schools/{schoolId}/suppliers/{id}")
    public SupplierResponse get(@PathVariable("schoolId") Long schoolId, @PathVariable("id") Long id) {
        return service.get(schoolId, id);
    }

    @PostMapping("/api/schools/{schoolId}/suppliers")
    @ResponseStatus(HttpStatus.CREATED)
    public SupplierResponse create(@PathVariable("schoolId") Long schoolId, @Valid @RequestBody CreateSupplierRequest request) {
        return service.create(schoolId, request);
    }

    @PutMapping("/api/schools/{schoolId}/suppliers/{id}")
    public SupplierResponse update(@PathVariable("schoolId") Long schoolId, @PathVariable("id") Long id, @Valid @RequestBody UpdateSupplierRequest request) {
        return service.update(schoolId, id, request);
    }
}
