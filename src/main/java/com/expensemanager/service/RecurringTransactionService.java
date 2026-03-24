package com.expensemanager.service;

import com.expensemanager.dto.RecurringTransactionDTO;
import com.expensemanager.model.RecurringTransaction;
import com.expensemanager.model.Transaction;
import com.expensemanager.repository.RecurringTransactionRepository;
import com.expensemanager.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class RecurringTransactionService {

    private final RecurringTransactionRepository recurringRepo;
    private final TransactionRepository transactionRepo;

    public List<RecurringTransaction> getAll() {
        return recurringRepo.findByActiveTrue();
    }

    @Transactional
    public RecurringTransaction create(RecurringTransactionDTO dto) {
        RecurringTransaction r = RecurringTransaction.builder()
                .description(dto.getDescription())
                .amount(dto.getAmount())
                .category(dto.getCategory())
                .type(dto.getType())
                .frequency(dto.getFrequency())
                .paymentMethod(dto.getPaymentMethod())
                .nextDueDate(dto.getNextDueDate())
                .active(true)
                .build();
        return recurringRepo.save(r);
    }

    @Transactional
    public Transaction applyNow(Long id) {
        RecurringTransaction r = recurringRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Recurring not found: " + id));

        Transaction t = Transaction.builder()
                .description(r.getDescription())
                .amount(r.getAmount())
                .category(r.getCategory())
                .type(r.getType())
                .date(r.getNextDueDate())
                .paymentMethod(r.getPaymentMethod())
                .tags("recurring")
                .note("Auto-applied from recurring")
                .build();
        transactionRepo.save(t);

        r.setNextDueDate(advanceDate(r.getNextDueDate(), r.getFrequency()));
        recurringRepo.save(r);
        return t;
    }

    @Transactional
    public void deactivate(Long id) {
        RecurringTransaction r = recurringRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Recurring not found: " + id));
        r.setActive(false);
        recurringRepo.save(r);
    }

    @Transactional
    public void delete(Long id) {
        recurringRepo.deleteById(id);
    }

    @Scheduled(cron = "0 0 8 * * *")
    @Transactional
    public void autoApplyDueRecurring() {
        List<RecurringTransaction> due = recurringRepo
                .findByNextDueDateLessThanEqualAndActiveTrue(LocalDate.now());
        for (RecurringTransaction r : due) {
            Transaction t = Transaction.builder()
                    .description(r.getDescription())
                    .amount(r.getAmount())
                    .category(r.getCategory())
                    .type(r.getType())
                    .date(r.getNextDueDate())
                    .paymentMethod(r.getPaymentMethod())
                    .tags("recurring")
                    .note("Auto-applied")
                    .build();
            transactionRepo.save(t);
            r.setNextDueDate(advanceDate(r.getNextDueDate(), r.getFrequency()));
            recurringRepo.save(r);
        }
    }

    private LocalDate advanceDate(LocalDate date, String frequency) {
        return switch (frequency.toLowerCase()) {
            case "daily" -> date.plusDays(1);
            case "weekly" -> date.plusWeeks(1);
            case "yearly" -> date.plusYears(1);
            default -> date.plusMonths(1);
        };
    }
}
