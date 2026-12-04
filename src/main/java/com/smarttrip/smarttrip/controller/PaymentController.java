package com.smarttrip.smarttrip.controller;

import com.smarttrip.smarttrip.dto.request.*;
import com.smarttrip.smarttrip.dto.response.*;
import com.smarttrip.smarttrip.service.PaymentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
public class PaymentController {
    private final PaymentService service;

    public PaymentController(PaymentService service) {
        this.service = service;
    }

    @GetMapping("/api/schools/{schoolId}/expenses/{expenseId}/payments")
    public List<PaymentResponse> list(@PathVariable("schoolId") Long schoolId, @PathVariable("expenseId") Long expenseId) {
        return service.list(schoolId, expenseId);
    }

    @GetMapping("/api/schools/{schoolId}/payments/{id}")
    public PaymentResponse get(@PathVariable("schoolId") Long schoolId, @PathVariable("id") Long id) {
        return service.get(schoolId, id);
    }

    @PostMapping("/api/schools/{schoolId}/expenses/{expenseId}/payments")
    @ResponseStatus(HttpStatus.CREATED)
    public PaymentResponse create(@PathVariable("schoolId") Long schoolId, @PathVariable("expenseId") Long expenseId, @Valid @RequestBody CreatePaymentRequest request) {
        return service.create(schoolId, expenseId, request);
    }

    @PutMapping("/api/schools/{schoolId}/payments/{id}")
    public PaymentResponse update(@PathVariable("schoolId") Long schoolId, @PathVariable("id") Long id, @Valid @RequestBody UpdatePaymentRequest request) {
        return service.update(schoolId, id, request);
    }

    @PostMapping("/api/schools/{schoolId}/payments/{id}/cancel")
    public PaymentResponse cancel(@PathVariable("schoolId") Long schoolId, @PathVariable("id") Long id) {
        return service.cancel(schoolId, id);
    }
}
