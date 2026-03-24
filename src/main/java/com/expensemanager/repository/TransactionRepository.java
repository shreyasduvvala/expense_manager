package com.expensemanager.repository;

import com.expensemanager.model.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    List<Transaction> findByTypeOrderByDateDesc(String type);

    List<Transaction> findByDateBetweenOrderByDateDesc(LocalDate start, LocalDate end);

    List<Transaction> findByCategoryOrderByDateDesc(String category);

    List<Transaction> findByTypeAndDateBetweenOrderByDateDesc(String type, LocalDate start, LocalDate end);

    List<Transaction> findAllByOrderByDateDesc();

    @Query("SELECT t FROM Transaction t WHERE " +
           "(:type IS NULL OR t.type = :type) AND " +
           "(:category IS NULL OR t.category = :category) AND " +
           "(:startDate IS NULL OR t.date >= :startDate) AND " +
           "(:endDate IS NULL OR t.date <= :endDate) AND " +
           "(:keyword IS NULL OR LOWER(t.description) LIKE LOWER(CONCAT('%', :keyword, '%')) OR LOWER(t.note) LIKE LOWER(CONCAT('%', :keyword, '%'))) " +
           "ORDER BY t.date DESC")
    List<Transaction> findByFilters(
        @Param("type") String type,
        @Param("category") String category,
        @Param("startDate") LocalDate startDate,
        @Param("endDate") LocalDate endDate,
        @Param("keyword") String keyword
    );

    @Query("SELECT SUM(t.amount) FROM Transaction t WHERE t.type = :type AND t.date BETWEEN :start AND :end")
    BigDecimal sumByTypeAndDateBetween(@Param("type") String type, @Param("start") LocalDate start, @Param("end") LocalDate end);

    @Query("SELECT t.category, SUM(t.amount) FROM Transaction t WHERE t.type = 'expense' AND t.date BETWEEN :start AND :end GROUP BY t.category ORDER BY SUM(t.amount) DESC")
    List<Object[]> sumExpensesByCategory(@Param("start") LocalDate start, @Param("end") LocalDate end);

    @Query("SELECT FUNCTION('FORMATDATETIME', t.date, 'yyyy-MM'), SUM(t.amount) FROM Transaction t WHERE t.type = :type GROUP BY FUNCTION('FORMATDATETIME', t.date, 'yyyy-MM') ORDER BY FUNCTION('FORMATDATETIME', t.date, 'yyyy-MM')")
    List<Object[]> monthlyTotalsByType(@Param("type") String type);

    @Query("SELECT t.date, SUM(t.amount) FROM Transaction t WHERE t.type = 'expense' GROUP BY t.date ORDER BY SUM(t.amount) DESC")
    List<Object[]> topSpendingDays();

    @Query("SELECT t.paymentMethod, COUNT(t) FROM Transaction t GROUP BY t.paymentMethod")
    List<Object[]> paymentMethodStats();

    @Query("SELECT t FROM Transaction t ORDER BY t.date DESC")
    List<Transaction> findRecentTransactions(org.springframework.data.domain.Pageable pageable);
}
