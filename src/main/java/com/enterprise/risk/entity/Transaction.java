package com.enterprise.risk.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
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
    @Digits(integer = 17, fraction = 2, message = "must have at most 2 decimal places")
    @DecimalMax(value = "99999999999999999.99", message = "is too large")
    @Column(precision = 19, scale = 2, nullable = false)
    private BigDecimal amount;

    @NotBlank
    @Size(max = 32)
    private String transactionType;

    private LocalDateTime timestamp;

    /** FLAGGED when the fraud check raised an alert; otherwise the status sent, or COMPLETED. */
    @Size(max = 32)
    private String status;
}
