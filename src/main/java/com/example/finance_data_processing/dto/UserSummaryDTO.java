package com.example.finance_data_processing.dto;

import lombok.Builder;
import lombok.Data;

import java.util.UUID;

@Data
@Builder
public class UserSummaryDTO {
    private UUID id;
    private String name;
    private String email;
}
