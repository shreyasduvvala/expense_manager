package com.expensemanager.config;

import com.expensemanager.model.*;
import com.expensemanager.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final CategoryRepository categoryRepository;
    private final TransactionRepository transactionRepository;
    private final BudgetRepository budgetRepository;
    private final RecurringTransactionRepository recurringRepository;

    @Override
    public void run(String... args) {
        seedCategories();
        seedBudgets();
        seedTransactions();
        seedRecurring();
    }

    private void seedCategories() {
        if (categoryRepository.count() > 0) return;
        List<Category> categories = List.of(
            Category.builder().name("Food").icon("🍽").color("#1D9E75").type("expense").build(),
            Category.builder().name("Transport").icon("🚌").color("#378ADD").type("expense").build(),
            Category.builder().name("Housing").icon("🏠").color("#7F77DD").type("expense").build(),
            Category.builder().name("Entertainment").icon("🎬").color("#D85A30").type("expense").build(),
            Category.builder().name("Health").icon("💊").color("#D4537E").type("expense").build(),
            Category.builder().name("Shopping").icon("🛍").color("#BA7517").type("expense").build(),
            Category.builder().name("Education").icon("📚").color("#5DCAA5").type("expense").build(),
            Category.builder().name("Utilities").icon("💡").color("#888780").type("expense").build(),
            Category.builder().name("Salary").icon("💼").color("#1D9E75").type("income").build(),
            Category.builder().name("Freelance").icon("💻").color("#0F6E56").type("income").build(),
            Category.builder().name("Investment").icon("📈").color("#3B6D11").type("income").build(),
            Category.builder().name("Other").icon("📋").color("#888780").type("both").build()
        );
        categoryRepository.saveAll(categories);
    }

    private void seedBudgets() {
        if (budgetRepository.count() > 0) return;
        List<Budget> budgets = List.of(
            Budget.builder().category("Food").monthlyLimit(new BigDecimal("8000")).build(),
            Budget.builder().category("Transport").monthlyLimit(new BigDecimal("3000")).build(),
            Budget.builder().category("Housing").monthlyLimit(new BigDecimal("15000")).build(),
            Budget.builder().category("Entertainment").monthlyLimit(new BigDecimal("2000")).build(),
            Budget.builder().category("Health").monthlyLimit(new BigDecimal("3000")).build(),
            Budget.builder().category("Shopping").monthlyLimit(new BigDecimal("5000")).build(),
            Budget.builder().category("Utilities").monthlyLimit(new BigDecimal("2500")).build()
        );
        budgetRepository.saveAll(budgets);
    }

    private void seedTransactions() {
        if (transactionRepository.count() > 0) return;
        LocalDate now = LocalDate.now();
        List<Transaction> txns = List.of(
            Transaction.builder().description("Monthly Salary").amount(new BigDecimal("55000")).date(now.withDayOfMonth(1)).category("Salary").type("income").paymentMethod("Net banking").tags("work").note("March salary").build(),
            Transaction.builder().description("Freelance Project").amount(new BigDecimal("12000")).date(now.withDayOfMonth(5)).category("Freelance").type("income").paymentMethod("Net banking").tags("work").note("Client A").build(),
            Transaction.builder().description("House Rent").amount(new BigDecimal("14000")).date(now.withDayOfMonth(2)).category("Housing").type("expense").paymentMethod("UPI").tags("fixed").note("").build(),
            Transaction.builder().description("Groceries").amount(new BigDecimal("2800")).date(now.withDayOfMonth(6)).category("Food").type("expense").paymentMethod("UPI").tags("essential").note("").build(),
            Transaction.builder().description("Metro Card").amount(new BigDecimal("500")).date(now.withDayOfMonth(7)).category("Transport").type("expense").paymentMethod("Cash").tags("").note("").build(),
            Transaction.builder().description("Netflix").amount(new BigDecimal("649")).date(now.withDayOfMonth(10)).category("Entertainment").type("expense").paymentMethod("Credit card").tags("subscription").note("").build(),
            Transaction.builder().description("Pharmacy").amount(new BigDecimal("450")).date(now.withDayOfMonth(12)).category("Health").type("expense").paymentMethod("Cash").tags("").note("").build(),
            Transaction.builder().description("Clothes").amount(new BigDecimal("2200")).date(now.withDayOfMonth(14)).category("Shopping").type("expense").paymentMethod("Credit card").tags("").note("").build(),
            Transaction.builder().description("Electricity Bill").amount(new BigDecimal("1200")).date(now.withDayOfMonth(8)).category("Utilities").type("expense").paymentMethod("UPI").tags("fixed").note("").build(),
            Transaction.builder().description("Restaurant Dinner").amount(new BigDecimal("1800")).date(now.withDayOfMonth(15)).category("Food").type("expense").paymentMethod("Credit card").tags("dining").note("Birthday dinner").build(),
            // Previous month
            Transaction.builder().description("Monthly Salary").amount(new BigDecimal("55000")).date(now.minusMonths(1).withDayOfMonth(1)).category("Salary").type("income").paymentMethod("Net banking").tags("work").note("").build(),
            Transaction.builder().description("House Rent").amount(new BigDecimal("14000")).date(now.minusMonths(1).withDayOfMonth(2)).category("Housing").type("expense").paymentMethod("UPI").tags("fixed").note("").build(),
            Transaction.builder().description("Groceries").amount(new BigDecimal("3100")).date(now.minusMonths(1).withDayOfMonth(8)).category("Food").type("expense").paymentMethod("UPI").tags("essential").note("").build(),
            Transaction.builder().description("Cab Rides").amount(new BigDecimal("1200")).date(now.minusMonths(1).withDayOfMonth(14)).category("Transport").type("expense").paymentMethod("UPI").tags("").note("").build(),
            Transaction.builder().description("Online Course").amount(new BigDecimal("4999")).date(now.minusMonths(1).withDayOfMonth(20)).category("Education").type("expense").paymentMethod("Credit card").tags("learning").note("Spring Boot course").build(),
            // Two months ago
            Transaction.builder().description("Monthly Salary").amount(new BigDecimal("55000")).date(now.minusMonths(2).withDayOfMonth(1)).category("Salary").type("income").paymentMethod("Net banking").tags("work").note("").build(),
            Transaction.builder().description("House Rent").amount(new BigDecimal("13500")).date(now.minusMonths(2).withDayOfMonth(2)).category("Housing").type("expense").paymentMethod("UPI").tags("fixed").note("").build(),
            Transaction.builder().description("Doctor Visit").amount(new BigDecimal("800")).date(now.minusMonths(2).withDayOfMonth(10)).category("Health").type("expense").paymentMethod("Cash").tags("").note("").build(),
            Transaction.builder().description("Investment Return").amount(new BigDecimal("3500")).date(now.minusMonths(2).withDayOfMonth(15)).category("Investment").type("income").paymentMethod("Net banking").tags("passive").note("Mutual fund").build()
        );
        transactionRepository.saveAll(txns);
    }

    private void seedRecurring() {
        if (recurringRepository.count() > 0) return;
        LocalDate nextMonth = LocalDate.now().plusMonths(1).withDayOfMonth(1);
        List<RecurringTransaction> recurring = List.of(
            RecurringTransaction.builder().description("House Rent").amount(new BigDecimal("14000")).category("Housing").type("expense").frequency("monthly").paymentMethod("UPI").nextDueDate(nextMonth.withDayOfMonth(2)).active(true).build(),
            RecurringTransaction.builder().description("Netflix Subscription").amount(new BigDecimal("649")).category("Entertainment").type("expense").frequency("monthly").paymentMethod("Credit card").nextDueDate(nextMonth.withDayOfMonth(10)).active(true).build(),
            RecurringTransaction.builder().description("Monthly Salary").amount(new BigDecimal("55000")).category("Salary").type("income").frequency("monthly").paymentMethod("Net banking").nextDueDate(nextMonth.withDayOfMonth(1)).active(true).build()
        );
        recurringRepository.saveAll(recurring);
    }
}
