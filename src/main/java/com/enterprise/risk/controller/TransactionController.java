package com.enterprise.risk.controller;

import com.enterprise.risk.entity.Transaction;
import com.enterprise.risk.service.TransactionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/transactions")
@RequiredArgsConstructor
public class TransactionController {

    private final TransactionService service;

    /** Records a transaction; one above the high-value threshold raises a fraud alert and is FLAGGED. */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Transaction create(@Valid @RequestBody Transaction t) {
        return service.createTransaction(t);
    }

    @GetMapping
    public List<Transaction> all() {
        return service.getAllTransactions();
    }
}
