package com.fullStack.expenseTracker.repositories;

import com.fullStack.expenseTracker.models.Budget;
import com.fullStack.expenseTracker.models.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface BudgetRepository extends JpaRepository<Budget, Long> {
    
    Optional<Budget> findByUserAndMonthAndYear(User user, int month, int year);
    
    boolean existsByUserAndMonthAndYear(User user, int month, int year);
}