package com.expensemanager.controller;

import com.expensemanager.dto.*;
import com.expensemanager.model.Transaction;
import com.expensemanager.service.TransactionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/transactions")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class TransactionController {

    private final TransactionService transactionService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<Transaction>>> getAll(
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(required = false) String keyword) {

        List<Transaction> list = transactionService.getFilteredTransactions(type, category, startDate, endDate, keyword);
        return ResponseEntity.ok(ApiResponse.success(list));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Transaction>> getById(@PathVariable Long id) {
        return transactionService.getById(id)
                .map(t -> ResponseEntity.ok(ApiResponse.success(t)))
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<ApiResponse<Transaction>> create(@Valid @RequestBody TransactionDTO dto) {
        Transaction created = transactionService.create(dto);
        return ResponseEntity.ok(ApiResponse.success("Transaction created", created));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<Transaction>> update(@PathVariable Long id, @Valid @RequestBody TransactionDTO dto) {
        Transaction updated = transactionService.update(id, dto);
        return ResponseEntity.ok(ApiResponse.success("Transaction updated", updated));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
        transactionService.delete(id);
        return ResponseEntity.ok(ApiResponse.success("Transaction deleted", null));
    }

    @GetMapping("/summary")
    public ResponseEntity<ApiResponse<SummaryDTO>> getSummary(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {

        if (startDate == null) startDate = YearMonth.now().atDay(1);
        if (endDate == null) endDate = YearMonth.now().atEndOfMonth();

        SummaryDTO summary = transactionService.getSummary(startDate, endDate);
        return ResponseEntity.ok(ApiResponse.success(summary));
    }

    @GetMapping("/report")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getReport() {
        return ResponseEntity.ok(ApiResponse.success(transactionService.getReportData()));
    }

    @GetMapping("/recent")
    public ResponseEntity<ApiResponse<List<Transaction>>> getRecent(
            @RequestParam(defaultValue = "5") int limit) {
        return ResponseEntity.ok(ApiResponse.success(transactionService.getRecentTransactions(limit)));
    }

    @GetMapping("/category-expenses")
    public ResponseEntity<ApiResponse<Map<String, java.math.BigDecimal>>> getCategoryExpenses(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {

        if (startDate == null) startDate = YearMonth.now().atDay(1);
        if (endDate == null) endDate = YearMonth.now().atEndOfMonth();
        return ResponseEntity.ok(ApiResponse.success(transactionService.getCategoryExpenses(startDate, endDate)));
    }
}
