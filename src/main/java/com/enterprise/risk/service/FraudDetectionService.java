package com.enterprise.risk.service;

import com.enterprise.risk.entity.FraudAlert;
import com.enterprise.risk.entity.Transaction;
import com.enterprise.risk.repository.FraudAlertRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class FraudDetectionService {

    private final FraudAlertRepository repository;

    /** Raises a HIGH alert for a transaction above the high-value threshold; returns whether it did. */
    public boolean detectFraud(Transaction tx) {
        if (tx.getAmount().compareTo(RiskAnalysisService.HIGH_VALUE_THRESHOLD) > 0) {
            FraudAlert alert = new FraudAlert();
            alert.setTransactionId(tx.getId());
            alert.setAlertType("High Value Transaction");
            alert.setSeverity("HIGH");
            alert.setCreatedAt(LocalDateTime.now());
            repository.save(alert);
            return true;
        }
        return false;
    }
}
