package com.expensemanager.controller;

import com.expensemanager.dto.*;
import com.expensemanager.model.Budget;
import com.expensemanager.service.BudgetService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.YearMonth;
import java.util.List;

@RestController
@RequestMapping("/api/budgets")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class BudgetController {

    private final BudgetService budgetService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<BudgetDTO>>> getAll(
            @RequestParam(required = false) String month) {
        YearMonth ym = month != null ? YearMonth.parse(month) : YearMonth.now();
        return ResponseEntity.ok(ApiResponse.success(budgetService.getAllBudgetsWithStatus(ym)));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<Budget>> save(@Valid @RequestBody BudgetDTO dto) {
        Budget saved = budgetService.saveOrUpdate(dto);
        return ResponseEntity.ok(ApiResponse.success("Budget saved", saved));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
        budgetService.delete(id);
        return ResponseEntity.ok(ApiResponse.success("Budget deleted", null));
    }
}
