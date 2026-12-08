package com.enterprise.risk.service;

import com.enterprise.risk.ai.PythonRiskAnalyzer;
import com.enterprise.risk.dto.RiskAssessment;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class RiskAnalysisService {

    /** Amounts above this are high risk; FraudDetectionService raises an alert at the same level. */
    public static final BigDecimal HIGH_VALUE_THRESHOLD = new BigDecimal("10000");

    private final PythonRiskAnalyzer analyzer;

    /** Uses the external script when it is installed, otherwise the high-value rule. */
    public RiskAssessment analyzeRisk(BigDecimal amount) {
        return analyzer.analyze(amount)
                .map(level -> new RiskAssessment(amount, level, "python-script"))
                .orElseGet(() -> new RiskAssessment(amount,
                        amount.compareTo(HIGH_VALUE_THRESHOLD) > 0 ? "HIGH" : "LOW", "rules"));
    }
}
