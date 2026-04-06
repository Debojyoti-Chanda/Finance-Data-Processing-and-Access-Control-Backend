package com.example.finance_data_processing.dto;

import com.example.finance_data_processing.model.TransactionType;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
public class TransactionResponseDTO {

    private Long id;
    private BigDecimal amount;
    private TransactionType type;
    private String category;
    private LocalDateTime transactionDate;
    private String description;
    private LocalDateTime createdAt;

    private UserSummaryDTO createdBy;
}
