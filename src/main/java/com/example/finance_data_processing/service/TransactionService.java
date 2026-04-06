package com.example.finance_data_processing.service;


import com.example.finance_data_processing.model.TransactionType;
import com.example.finance_data_processing.model.Transactions;
import com.example.finance_data_processing.repository.TransactionRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.persistence.criteria.Predicate;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;



@Service
@RequiredArgsConstructor
public class TransactionService {
    private final TransactionRepository repository;

    // 1. Create Record
    @Transactional
    public Transactions createTransaction(Transactions transaction) {
        // Additional business logic (e.g., verifying user limits) can go here
        org.springframework.security.core.Authentication authentication = org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof com.example.finance_data_processing.model.SecurityUser) {
            com.example.finance_data_processing.model.SecurityUser secUser = (com.example.finance_data_processing.model.SecurityUser) authentication.getPrincipal();
            transaction.setCreatedBy(secUser.getUser());
        }

        return repository.save(transaction);
    }

    // 2. View All / Filtering
    public List<Transactions> getFilteredTransactions(
            String category,
            TransactionType type,
            LocalDateTime startDate,
            LocalDateTime endDate) {

        return repository.findAll((Specification<Transactions>) (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (category != null && !category.isEmpty()) {
                predicates.add(cb.equal(root.get("category"), category));
            }
            if (type != null) {
                predicates.add(cb.equal(root.get("type"), type));
            }
            if (startDate != null && endDate != null) {
                predicates.add(cb.between(root.get("transactionDate"), startDate, endDate));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        });
    }

    // 3. View Single Record
    public Transactions getTransactionById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Transaction not found with id: " + id));
    }

    // 4. Update Record
    @Transactional
    public Transactions updateTransaction(Long id, Transactions updatedDetails) {
        Transactions existing = getTransactionById(id);

        existing.setAmount(updatedDetails.getAmount());
        existing.setType(updatedDetails.getType());
        existing.setCategory(updatedDetails.getCategory());
        existing.setTransactionDate(updatedDetails.getTransactionDate());
        existing.setDescription(updatedDetails.getDescription());

        return repository.save(existing);
    }

    // 5. Delete Record
    @Transactional
    public void deleteTransaction(Long id) {
        if (!repository.existsById(id)) {
            throw new EntityNotFoundException("Cannot delete. Transaction not found with id: " + id);
        }
        repository.deleteById(id);
    }

    public Map<String, Object> getDashboardSummary() {
        return Map.of(
                "totalIncome", repository.sumAmountByType(TransactionType.INCOME),
                "totalExpenses", repository.sumAmountByType(TransactionType.EXPENSE),
                "netBalance", repository.calculateNetBalance(),
                "recentActivity", repository.findFirst10ByOrderByTransactionDateDesc()
        );
    }
}
