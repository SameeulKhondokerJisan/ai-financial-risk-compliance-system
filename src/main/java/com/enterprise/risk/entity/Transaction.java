package com.enterprise.risk.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Data
public class Transaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull
    private Long customerId;

    @NotNull
    @DecimalMin(value = "0.01", message = "must be at least 0.01")
    @Column(precision = 19, scale = 2, nullable = false)
    private BigDecimal amount;

    @NotBlank
    private String transactionType;

    private LocalDateTime timestamp;

    /** FLAGGED when the fraud check raised an alert; otherwise the status sent, or COMPLETED. */
    private String status;
}
