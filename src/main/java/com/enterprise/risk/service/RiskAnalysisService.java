package com.enterprise.risk.service;

import com.enterprise.risk.ai.PythonRiskAnalyzer;
import com.enterprise.risk.dto.RiskAssessment;
import com.enterprise.risk.exception.InvalidRequestException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class RiskAnalysisService {

    /** Amounts above this are high risk; FraudDetectionService raises an alert at the same level. */
    public static final BigDecimal HIGH_VALUE_THRESHOLD = new BigDecimal("10000");

    /** Largest amount the DECIMAL(19,2) columns hold. */
    public static final BigDecimal MAX_AMOUNT = new BigDecimal("99999999999999999.99");

    private final PythonRiskAnalyzer analyzer;

    /**
     * Rejects amounts that are not positive, too large or finer than a cent. compareTo comes first:
     * it is cheap even for 1E+2147483647, which toPlainString would expand into billions of digits.
     */
    public static void requireValidAmount(BigDecimal amount) {
        if (amount.signum() <= 0) {
            throw new InvalidRequestException("Amount must be greater than 0");
        }
        if (amount.compareTo(MAX_AMOUNT) > 0) {
            throw new InvalidRequestException("Amount must be at most " + MAX_AMOUNT.toPlainString());
        }
        if (amount.scale() > 2 && amount.stripTrailingZeros().scale() > 2) {
            throw new InvalidRequestException("Amount must have at most 2 decimal places");
        }
    }

    /** Uses the external script when it is installed, otherwise the high-value rule. */
    public RiskAssessment analyzeRisk(BigDecimal amount) {
        requireValidAmount(amount);
        return analyzer.analyze(amount)
                .map(level -> new RiskAssessment(amount, level, "python-script"))
                .orElseGet(() -> new RiskAssessment(amount,
                        amount.compareTo(HIGH_VALUE_THRESHOLD) > 0 ? "HIGH" : "LOW", "rules"));
    }
}
