package com.fullStack.expenseTracker.repositories;

import com.fullStack.expenseTracker.models.Transaction;
import com.fullStack.expenseTracker.models.User;
import com.fullStack.expenseTracker.models.Category;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    
    Page<Transaction> findByUser(User user, Pageable pageable);
    
    @Query("SELECT t FROM Transaction t WHERE t.user = :user AND " +
           "(LOWER(t.description) LIKE LOWER(CONCAT('%', :searchKey, '%')) OR " +
           "LOWER(t.category.categoryName) LIKE LOWER(CONCAT('%', :searchKey, '%')))")
    Page<Transaction> findByUserAndSearchKey(@Param("user") User user, 
                                           @Param("searchKey") String searchKey, 
                                           Pageable pageable);
    
    @Query("SELECT t FROM Transaction t WHERE t.user = :user AND t.category.transactionType.transactionTypeId = :transactionTypeId")
    Page<Transaction> findByUserAndTransactionType(@Param("user") User user, 
                                                  @Param("transactionTypeId") Long transactionTypeId, 
                                                  Pageable pageable);
    
    @Query("SELECT SUM(t.amount) FROM Transaction t WHERE t.user.id = :userId AND " +
           "t.category.transactionType.transactionTypeId = :transactionTypeId AND " +
           "MONTH(t.date) = :month AND YEAR(t.date) = :year")
    BigDecimal getTotalIncomeOrExpense(@Param("userId") Long userId,
                                      @Param("transactionTypeId") Long transactionTypeId,
                                      @Param("month") int month,
                                      @Param("year") int year);
    
    @Query("SELECT COUNT(t) FROM Transaction t WHERE t.user.id = :userId AND " +
           "MONTH(t.date) = :month AND YEAR(t.date) = :year")
    Long getTotalNoOfTransactions(@Param("userId") Long userId,
                                 @Param("month") int month,
                                 @Param("year") int year);
    
    @Query("SELECT SUM(t.amount) FROM Transaction t WHERE t.user.email = :email AND " +
           "t.category.categoryId = :categoryId AND " +
           "MONTH(t.date) = :month AND YEAR(t.date) = :year")
    BigDecimal getTotalByCategory(@Param("email") String email,
                                 @Param("categoryId") Long categoryId,
                                 @Param("month") int month,
                                 @Param("year") int year);
    
    @Query("SELECT MONTH(t.date) as month, YEAR(t.date) as year, " +
           "SUM(CASE WHEN t.category.transactionType.transactionTypeName = 'income' THEN t.amount ELSE 0 END) as income, " +
           "SUM(CASE WHEN t.category.transactionType.transactionTypeName = 'expense' THEN t.amount ELSE 0 END) as expense " +
           "FROM Transaction t WHERE t.user.email = :email " +
           "GROUP BY YEAR(t.date), MONTH(t.date) " +
           "ORDER BY YEAR(t.date) DESC, MONTH(t.date) DESC")
    List<Object[]> getMonthlySummaryByUser(@Param("email") String email);
}