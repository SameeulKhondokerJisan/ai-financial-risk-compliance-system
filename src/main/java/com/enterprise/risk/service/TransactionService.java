package com.enterprise.risk.service;

import com.enterprise.risk.entity.Transaction;
import com.enterprise.risk.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TransactionService {

    private final TransactionRepository repository;
    private final FraudDetectionService fraudService;

    /** Saves the transaction, runs the fraud check and marks it FLAGGED when an alert was raised. */
    @Transactional
    public Transaction createTransaction(Transaction transaction) {
        // An id in the request body would make save() overwrite that transaction.
        transaction.setId(null);
        transaction.setTimestamp(LocalDateTime.now());
        Transaction saved = repository.save(transaction);
        if (fraudService.detectFraud(saved)) {
            saved.setStatus("FLAGGED");
        } else if (saved.getStatus() == null || saved.getStatus().isBlank()) {
            saved.setStatus("COMPLETED");
        }
        return repository.save(saved);
    }

    public List<Transaction> getAllTransactions() {
        return repository.findAll();
    }
}
