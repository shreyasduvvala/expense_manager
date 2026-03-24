package com.expensemanager.controller;

import com.expensemanager.dto.*;
import com.expensemanager.model.RecurringTransaction;
import com.expensemanager.model.Transaction;
import com.expensemanager.service.RecurringTransactionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/recurring")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class RecurringTransactionController {

    private final RecurringTransactionService recurringService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<RecurringTransaction>>> getAll() {
        return ResponseEntity.ok(ApiResponse.success(recurringService.getAll()));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<RecurringTransaction>> create(@Valid @RequestBody RecurringTransactionDTO dto) {
        return ResponseEntity.ok(ApiResponse.success("Recurring created", recurringService.create(dto)));
    }

    @PostMapping("/{id}/apply")
    public ResponseEntity<ApiResponse<Transaction>> apply(@PathVariable Long id) {
        Transaction t = recurringService.applyNow(id);
        return ResponseEntity.ok(ApiResponse.success("Applied and transaction created", t));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
        recurringService.delete(id);
        return ResponseEntity.ok(ApiResponse.success("Deleted", null));
    }
}
