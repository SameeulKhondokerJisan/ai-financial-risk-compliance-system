package com.enterprise.risk.dto;

import java.math.BigDecimal;

/** Result of GET /risk/analyze/{amount}: the level and whether it came from the script or the built-in rule. */
public record RiskAssessment(BigDecimal amount, String riskLevel, String source) {
}
