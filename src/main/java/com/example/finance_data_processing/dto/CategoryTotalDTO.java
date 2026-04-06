package com.example.finance_data_processing.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
public class CategoryTotalDTO {
    private String category;
    private BigDecimal total;
}
