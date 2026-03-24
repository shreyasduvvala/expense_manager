package com.expensemanager.service;

import com.expensemanager.dto.*;
import com.expensemanager.model.Transaction;
import com.expensemanager.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TransactionService {

    private final TransactionRepository transactionRepository;

    public List<Transaction> getAllTransactions() {
        return transactionRepository.findAllByOrderByDateDesc();
    }

    public List<Transaction> getFilteredTransactions(String type, String category, LocalDate startDate, LocalDate endDate, String keyword) {
        return transactionRepository.findByFilters(type, category, startDate, endDate, keyword);
    }

    public Optional<Transaction> getById(Long id) {
        return transactionRepository.findById(id);
    }

    @Transactional
    public Transaction create(TransactionDTO dto) {
        Transaction t = Transaction.builder()
                .description(dto.getDescription())
                .amount(dto.getAmount())
                .date(dto.getDate())
                .category(dto.getCategory())
                .type(dto.getType())
                .paymentMethod(dto.getPaymentMethod())
                .note(dto.getNote())
                .tags(dto.getTags())
                .build();
        return transactionRepository.save(t);
    }

    @Transactional
    public Transaction update(Long id, TransactionDTO dto) {
        Transaction t = transactionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Transaction not found: " + id));
        t.setDescription(dto.getDescription());
        t.setAmount(dto.getAmount());
        t.setDate(dto.getDate());
        t.setCategory(dto.getCategory());
        t.setType(dto.getType());
        t.setPaymentMethod(dto.getPaymentMethod());
        t.setNote(dto.getNote());
        t.setTags(dto.getTags());
        return transactionRepository.save(t);
    }

    @Transactional
    public void delete(Long id) {
        if (!transactionRepository.existsById(id))
            throw new RuntimeException("Transaction not found: " + id);
        transactionRepository.deleteById(id);
    }

    public SummaryDTO getSummary(LocalDate startDate, LocalDate endDate) {
        BigDecimal income = Optional.ofNullable(
                transactionRepository.sumByTypeAndDateBetween("income", startDate, endDate))
                .orElse(BigDecimal.ZERO);
        BigDecimal expenses = Optional.ofNullable(
                transactionRepository.sumByTypeAndDateBetween("expense", startDate, endDate))
                .orElse(BigDecimal.ZERO);
        BigDecimal net = income.subtract(expenses);
        double savingsRate = income.compareTo(BigDecimal.ZERO) > 0
                ? net.divide(income, 4, RoundingMode.HALF_UP).multiply(BigDecimal.valueOf(100)).doubleValue()
                : 0;

        long count = transactionRepository.findByDateBetweenOrderByDateDesc(startDate, endDate).size();

        // avg monthly expense
        List<Object[]> monthly = transactionRepository.monthlyTotalsByType("expense");
        BigDecimal avgMonthly = monthly.isEmpty() ? BigDecimal.ZERO
                : expenses.divide(BigDecimal.valueOf(monthly.size()), 2, RoundingMode.HALF_UP);

        return SummaryDTO.builder()
                .totalIncome(income)
                .totalExpenses(expenses)
                .netBalance(net)
                .savingsRate(Math.round(savingsRate * 10.0) / 10.0)
                .transactionCount(count)
                .avgMonthlyExpense(avgMonthly)
                .period(startDate + " to " + endDate)
                .build();
    }

    public Map<String, Object> getReportData() {
        Map<String, Object> report = new LinkedHashMap<>();

        // Monthly income
        List<Object[]> monthlyIncome = transactionRepository.monthlyTotalsByType("income");
        List<Object[]> monthlyExpense = transactionRepository.monthlyTotalsByType("expense");

        Map<String, BigDecimal> incomeMap = new LinkedHashMap<>();
        monthlyIncome.forEach(r -> incomeMap.put(String.valueOf(r[0]), (BigDecimal) r[1]));

        Map<String, BigDecimal> expenseMap = new LinkedHashMap<>();
        monthlyExpense.forEach(r -> expenseMap.put(String.valueOf(r[0]), (BigDecimal) r[1]));

        // Merge all months
        Set<String> allMonths = new TreeSet<>();
        allMonths.addAll(incomeMap.keySet());
        allMonths.addAll(expenseMap.keySet());

        List<Map<String, Object>> monthlyData = new ArrayList<>();
        for (String month : allMonths) {
            Map<String, Object> m = new LinkedHashMap<>();
            BigDecimal inc = incomeMap.getOrDefault(month, BigDecimal.ZERO);
            BigDecimal exp = expenseMap.getOrDefault(month, BigDecimal.ZERO);
            BigDecimal savings = inc.subtract(exp);
            double rate = inc.compareTo(BigDecimal.ZERO) > 0
                    ? savings.divide(inc, 4, RoundingMode.HALF_UP).multiply(BigDecimal.valueOf(100)).doubleValue() : 0;
            m.put("month", month);
            m.put("income", inc);
            m.put("expense", exp);
            m.put("savings", savings);
            m.put("savingsRate", Math.round(rate * 10.0) / 10.0);
            monthlyData.add(m);
        }
        report.put("monthly", monthlyData);

        // Category breakdown (all time)
        List<Object[]> catData = transactionRepository.sumExpensesByCategory(
                LocalDate.of(2000, 1, 1), LocalDate.now());
        List<Map<String, Object>> categories = catData.stream().map(r -> {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("category", r[0]);
            m.put("total", r[1]);
            return m;
        }).collect(Collectors.toList());
        report.put("categoryBreakdown", categories);

        // Top spending days
        List<Object[]> topDays = transactionRepository.topSpendingDays();
        List<Map<String, Object>> days = topDays.stream().limit(10).map(r -> {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("date", r[0]);
            m.put("total", r[1]);
            return m;
        }).collect(Collectors.toList());
        report.put("topSpendingDays", days);

        // Payment method stats
        List<Object[]> pmStats = transactionRepository.paymentMethodStats();
        List<Map<String, Object>> pmList = pmStats.stream().map(r -> {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("method", r[0] != null ? r[0] : "Unknown");
            m.put("count", r[1]);
            return m;
        }).collect(Collectors.toList());
        report.put("paymentMethods", pmList);

        // Overall summary
        List<Transaction> all = transactionRepository.findAllByOrderByDateDesc();
        BigDecimal totalIncome = all.stream().filter(t -> "income".equals(t.getType()))
                .map(Transaction::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal totalExpense = all.stream().filter(t -> "expense".equals(t.getType()))
                .map(Transaction::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
        report.put("totalIncome", totalIncome);
        report.put("totalExpenses", totalExpense);
        report.put("netSavings", totalIncome.subtract(totalExpense));
        report.put("transactionCount", all.size());

        return report;
    }

    public List<Transaction> getRecentTransactions(int limit) {
        return transactionRepository.findRecentTransactions(PageRequest.of(0, limit));
    }

    public Map<String, BigDecimal> getCategoryExpenses(LocalDate start, LocalDate end) {
        List<Object[]> data = transactionRepository.sumExpensesByCategory(start, end);
        Map<String, BigDecimal> result = new LinkedHashMap<>();
        data.forEach(r -> result.put(String.valueOf(r[0]), (BigDecimal) r[1]));
        return result;
    }
}
