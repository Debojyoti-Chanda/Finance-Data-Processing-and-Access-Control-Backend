package com.example.finance_data_processing.repository;


import com.example.finance_data_processing.dto.CategoryTotalDTO;
import com.example.finance_data_processing.model.TransactionType;
import com.example.finance_data_processing.model.Transactions;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public interface TransactionRepository extends JpaRepository<Transactions, Long>, JpaSpecificationExecutor<Transactions> {
    // Find recent activity (e.g., last 10 transactions)
    List<Transactions> findFirst10ByOrderByTransactionDateDesc();

    // --- Core Requirements: Dashboard Aggregations ---

    /**
     * Calculates the total sum for a specific transaction type (INCOME or EXPENSE).
     * Returns BigDecimal.ZERO if no records are found to avoid NullPointerExceptions.
     */
    @Query("SELECT COALESCE(SUM(t.amount), 0) FROM Transactions t WHERE t.type = :type")
    BigDecimal sumAmountByType(@Param("type") TransactionType type);

    /**
     * Group totals by category for a specific type.
     * Useful for pie charts on the dashboard.
     */
    @Query("SELECT new com.example.finance_data_processing.dto.CategoryTotalDTO(t.category, SUM(t.amount)) " +
            "FROM Transactions t WHERE t.type = :type GROUP BY t.category")
    List<CategoryTotalDTO> sumAmountsGroupedByCategory(@Param("type") TransactionType type);

    /**
     * Calculate net balance (Income - Expense) in a single query.
     */
    @Query("SELECT SUM(CASE WHEN t.type = 'INCOME' THEN t.amount ELSE -t.amount END) FROM Transactions t")
    BigDecimal calculateNetBalance();

    /**
     * Spring Data JPA derives the query:
     * SELECT * FROM transactions WHERE transaction_date BETWEEN ?1 AND ?2
     */
    List<Transactions> findAllByTransactionDateBetween(LocalDateTime start, LocalDateTime end);
}
