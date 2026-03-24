package com.expensemanager.service;

import com.expensemanager.dto.BudgetDTO;
import com.expensemanager.model.Budget;
import com.expensemanager.repository.BudgetRepository;
import com.expensemanager.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BudgetService {

    private final BudgetRepository budgetRepository;
    private final TransactionRepository transactionRepository;

    public List<BudgetDTO> getAllBudgetsWithStatus(YearMonth yearMonth) {
        LocalDate start = yearMonth.atDay(1);
        LocalDate end = yearMonth.atEndOfMonth();

        return budgetRepository.findAll().stream().map(budget -> {
            BigDecimal spent = transactionRepository
                    .sumByTypeAndDateBetween("expense", start, end);
            if (spent == null) spent = BigDecimal.ZERO;

            // filter to just this category
            BigDecimal catSpent = transactionRepository
                    .sumExpensesByCategory(start, end)
                    .stream()
                    .filter(r -> budget.getCategory().equals(r[0]))
                    .map(r -> (BigDecimal) r[1])
                    .findFirst()
                    .orElse(BigDecimal.ZERO);

            BigDecimal remaining = budget.getMonthlyLimit().subtract(catSpent);
            double pct = budget.getMonthlyLimit().compareTo(BigDecimal.ZERO) > 0
                    ? catSpent.divide(budget.getMonthlyLimit(), 4, RoundingMode.HALF_UP)
                    .multiply(BigDecimal.valueOf(100)).doubleValue() : 0;

            String status = pct >= 100 ? "over" : pct >= 90 ? "danger" : pct >= 70 ? "warning" : "safe";

            return BudgetDTO.builder()
                    .id(budget.getId())
                    .category(budget.getCategory())
                    .monthlyLimit(budget.getMonthlyLimit())
                    .spent(catSpent)
                    .remaining(remaining)
                    .percentageUsed(Math.round(pct * 10.0) / 10.0)
                    .status(status)
                    .build();
        }).collect(Collectors.toList());
    }

    @Transactional
    public Budget saveOrUpdate(BudgetDTO dto) {
        Optional<Budget> existing = budgetRepository.findByCategory(dto.getCategory());
        Budget budget = existing.orElse(Budget.builder().build());
        budget.setCategory(dto.getCategory());
        budget.setMonthlyLimit(dto.getMonthlyLimit());
        return budgetRepository.save(budget);
    }

    @Transactional
    public void delete(Long id) {
        budgetRepository.deleteById(id);
    }

    public List<Budget> getAll() {
        return budgetRepository.findAll();
    }
}
