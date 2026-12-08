package com.enterprise.risk.controller;

import com.enterprise.risk.entity.FraudAlert;
import com.enterprise.risk.repository.FraudAlertRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/fraud")
@RequiredArgsConstructor
public class FraudController {

    private final FraudAlertRepository repository;

    @GetMapping("/alerts")
    public List<FraudAlert> getAlerts() {
        return repository.findAll();
    }
}
