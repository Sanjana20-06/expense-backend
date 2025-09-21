package com.fullStack.expenseTracker.repositories;

import com.fullStack.expenseTracker.models.TransactionType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface TransactionTypeRepository extends JpaRepository<TransactionType, Long> {
    
    Optional<TransactionType> findByTransactionTypeName(String transactionTypeName);
    
    boolean existsByTransactionTypeName(String transactionTypeName);
}