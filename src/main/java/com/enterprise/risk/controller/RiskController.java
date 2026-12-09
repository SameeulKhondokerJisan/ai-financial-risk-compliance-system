package com.enterprise.risk.controller;

import com.enterprise.risk.dto.RiskAssessment;
import com.enterprise.risk.service.RiskAnalysisService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@RestController
@RequestMapping("/risk")
@RequiredArgsConstructor
public class RiskController {

    private final RiskAnalysisService service;

    @GetMapping("/analyze/{amount}")
    public RiskAssessment analyze(@PathVariable BigDecimal amount) {
        return service.analyzeRisk(amount);
    }
}
