package com.fullStack.expenseTracker.repositories;

import com.fullStack.expenseTracker.models.SavedTransaction;
import com.fullStack.expenseTracker.models.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface SavedTransactionRepository extends JpaRepository<SavedTransaction, Long> {
    
    List<SavedTransaction> findByUser(User user);
}