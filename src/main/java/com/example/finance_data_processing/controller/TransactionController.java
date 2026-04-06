package com.example.finance_data_processing.controller;

import com.example.finance_data_processing.dto.DashboardSummaryDTO;
import com.example.finance_data_processing.dto.TransactionFilterRequest;
import com.example.finance_data_processing.dto.TransactionResponseDTO;
import com.example.finance_data_processing.dto.UserSummaryDTO;
import com.example.finance_data_processing.service.DashboardService;
import com.example.finance_data_processing.service.TransactionService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

import com.example.finance_data_processing.model.TransactionType;
import com.example.finance_data_processing.model.Transactions;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Tag(name = "Transactions", description = "Transactions API")
@RestController
@RequestMapping("/api/transactions")
@RequiredArgsConstructor
public class TransactionController {
    private final TransactionService transactionService;
    private final DashboardService dashboardService;

    // --- 1. VIEW RECORDS (Accessible by Viewer, Analyst, Admin) ---
    @Operation(summary = "Get all transactions", description = "Get all transactions with filters")
    @PostMapping("/filter")
    @PreAuthorize("hasAnyRole('VIEWER', 'ANALYST', 'ADMIN')")
    public ResponseEntity<List<TransactionResponseDTO>> getAllTransactions(@RequestBody TransactionFilterRequest request) {
        List<Transactions> transactions = transactionService.getFilteredTransactions(
                request.getCategory(),
                request.getType(),
                request.getStartDate(),
                request.getEndDate()
        );

        List<TransactionResponseDTO> dtos = transactions.stream().map(TransactionController::toDTO).toList();
        return ResponseEntity.ok(dtos);
    }

    // --- 2. DASHBOARD SUMMARY (Accessible by Analyst, Admin) ---
    @Operation(summary = "Get dashboard summary", description = "Get dashboard summary")
    @GetMapping("/summary")
    @PreAuthorize("hasAnyRole('ANALYST', 'ADMIN')")
    public ResponseEntity<DashboardSummaryDTO> getDashboardSummary() {
        return ResponseEntity.ok(dashboardService.getDashboardSummary());
    }

    // --- 3. CREATE RECORD (Restricted to Admin) ---
    @Operation(summary = "Create transaction", description = "Create transaction")  
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<TransactionResponseDTO> createTransaction(@Valid @RequestBody Transactions transaction) {
        Transactions created = transactionService.createTransaction(transaction);
        return new ResponseEntity<>(toDTO(created), HttpStatus.CREATED);
    }

    public static TransactionResponseDTO toDTO(Transactions transaction) {
        UserSummaryDTO userDTO = null;
        if (transaction.getCreatedBy() != null) {
            userDTO = UserSummaryDTO.builder()
                    .id(transaction.getCreatedBy().getId())
                    .name(transaction.getCreatedBy().getName())
                    .email(transaction.getCreatedBy().getEmail())
                    .build();
        }
        return TransactionResponseDTO.builder()
                .id(transaction.getId())
                .amount(transaction.getAmount())
                .type(transaction.getType())
                .category(transaction.getCategory())
                .transactionDate(transaction.getTransactionDate())
                .description(transaction.getDescription())
                .createdAt(transaction.getCreatedAt())
                .createdBy(userDTO)
                .build();
    }

    // --- 4. UPDATE RECORD (Restricted to Admin) ---
    @Operation(summary = "Update transaction", description = "Update transaction")  
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<TransactionResponseDTO> updateTransaction(
            @PathVariable Long id,
            @Valid @RequestBody Transactions transaction) {
        Transactions updated = transactionService.updateTransaction(id, transaction);
        return ResponseEntity.ok(toDTO(updated));
    }

    // --- 5. DELETE RECORD (Restricted to Admin) ---
    @Operation(summary = "Delete transaction", description = "Delete transaction")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteTransaction(@PathVariable Long id) {
        transactionService.deleteTransaction(id);
        return ResponseEntity.noContent().build();
    }
}
