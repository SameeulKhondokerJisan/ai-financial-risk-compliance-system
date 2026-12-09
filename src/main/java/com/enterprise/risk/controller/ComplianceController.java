package com.enterprise.risk.controller;

import com.enterprise.risk.entity.ComplianceReport;
import com.enterprise.risk.exception.InvalidRequestException;
import com.enterprise.risk.service.ComplianceService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/compliance")
@RequiredArgsConstructor
public class ComplianceController {

    private final ComplianceService service;

    /** Stores an AML report; the request body is the report text. */
    @PostMapping("/report")
    @ResponseStatus(HttpStatus.CREATED)
    public ComplianceReport generate(@RequestBody String details) {
        if (details == null || details.isBlank()) {
            throw new InvalidRequestException("Report details must not be empty");
        }
        if (details.length() > 255) {
            throw new InvalidRequestException("Report details must be at most 255 characters");
        }
        return service.generateReport(details);
    }
}
