package com.example.finance_data_processing.service;

import com.example.finance_data_processing.dto.CategoryTotalDTO;
import com.example.finance_data_processing.dto.DashboardSummaryDTO;
import com.example.finance_data_processing.model.TransactionType;
import com.example.finance_data_processing.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.TextStyle;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DashboardService {
    private final TransactionRepository transactionRepository;

    public DashboardSummaryDTO getDashboardSummary() {
        // 1. Calculate Core Totals
        BigDecimal totalIncome = transactionRepository.sumAmountByType(TransactionType.INCOME);
        BigDecimal totalExpenses = transactionRepository.sumAmountByType(TransactionType.EXPENSE);
        BigDecimal netBalance = totalIncome.subtract(totalExpenses);

        // 2. Get Category-wise Totals (using the custom query in repository)
        List<CategoryTotalDTO> categoryTotals = transactionRepository
                .sumAmountsGroupedByCategory(TransactionType.EXPENSE);

        // 3. Get Recent Activity and map to DTO
        var recentTransactions = transactionRepository.findFirst10ByOrderByTransactionDateDesc()
                .stream()
                .map(com.example.finance_data_processing.controller.TransactionController::toDTO)
                .toList();

        // 4. Monthly Trends (Logic to group last 6 months of data)
        Map<String, BigDecimal> monthlyTrends = calculateMonthlyTrends();

        return DashboardSummaryDTO.builder()
                .totalIncome(totalIncome)
                .totalExpenses(totalExpenses)
                .netBalance(netBalance)
                .categoryTotal(categoryTotals)
                .recentActivity(recentTransactions)
                .monthlyTrends(monthlyTrends)
                .build();
    }

    private Map<String, BigDecimal> calculateMonthlyTrends() {
        LocalDateTime sixMonthsAgo = LocalDateTime.now().minusMonths(6);

        // Fetching records from DB and grouping in memory for trend analysis
        return transactionRepository.findAllByTransactionDateBetween(sixMonthsAgo, LocalDateTime.now())
                .stream()
                .collect(Collectors.groupingBy(
                        t -> t.getTransactionDate().getMonth().getDisplayName(TextStyle.SHORT, Locale.ENGLISH),
                        LinkedHashMap::new,
                        Collectors.reducing(BigDecimal.ZERO,
                                t -> t.getType() == TransactionType.INCOME ? t.getAmount() : t.getAmount().negate(),
                                BigDecimal::add)));
    }
}
