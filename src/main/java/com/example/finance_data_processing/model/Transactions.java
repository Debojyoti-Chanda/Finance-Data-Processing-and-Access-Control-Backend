package com.example.finance_data_processing.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "transactions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Transactions {
        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Long id;

        @NotNull(message = "Amount is required")
        @DecimalMin(value = "0.01", message = "Amount must be greater than zero")
        @Column(nullable = false, precision = 19, scale = 2)
        private BigDecimal amount;

        @Enumerated(EnumType.STRING)
        @NotNull(message = "Transaction type (INCOME/EXPENSE) is required")
        @Column(nullable = false)
        private TransactionType type;

        @NotBlank(message = "Category is required")
        @Column(nullable = false)
        private String category;

        @NotNull(message = "Date is required")
        @Column(nullable = false)
        private LocalDateTime transactionDate;

        @Column(length = 500)
        private String description;

        // Auditing: Tracks which admin/user created the record
        @ManyToOne(fetch = FetchType.LAZY)
        @JoinColumn(name = "created_by_user_id")
        private User createdBy;

        @Column(name = "created_at", updatable = false)
        private LocalDateTime createdAt;

        @PrePersist
        protected void onCreate() {
            this.createdAt = LocalDateTime.now();
            if (this.transactionDate == null) {
                this.transactionDate = LocalDateTime.now();
            }
        }
}
