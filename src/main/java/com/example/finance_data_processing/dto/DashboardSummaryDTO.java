package com.example.finance_data_processing.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Data
@Builder
public class DashboardSummaryDTO {
    private BigDecimal totalIncome;
    private BigDecimal totalExpenses;
    private BigDecimal netBalance;
    private List<CategoryTotalDTO> categoryTotal;
    private List<TransactionResponseDTO> recentActivity;
    private Map<String, BigDecimal> monthlyTrends;
}
