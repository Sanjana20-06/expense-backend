package com.fullStack.expenseTracker.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import com.fullStack.expenseTracker.models.Category;
import com.fullStack.expenseTracker.models.TransactionType;
import com.fullStack.expenseTracker.repositories.CategoryRepository;
import com.fullStack.expenseTracker.repositories.TransactionTypeRepository;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private TransactionTypeRepository transactionTypeRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Override
    public void run(String... args) throws Exception {
        initializeData();
    }

    private void initializeData() {
        // Create transaction types if they don't exist
        if (!transactionTypeRepository.existsByTransactionTypeName("income")) {
            TransactionType income = new TransactionType("income");
            transactionTypeRepository.save(income);
        }

        if (!transactionTypeRepository.existsByTransactionTypeName("expense")) {
            TransactionType expense = new TransactionType("expense");
            transactionTypeRepository.save(expense);
        }

        // Create default categories
        TransactionType incomeType = transactionTypeRepository.findByTransactionTypeName("income").get();
        TransactionType expenseType = transactionTypeRepository.findByTransactionTypeName("expense").get();

        // Income categories
        if (!categoryRepository.existsByCategoryNameAndTransactionType("Salary", incomeType)) {
            categoryRepository.save(new Category("Salary", incomeType));
        }
        if (!categoryRepository.existsByCategoryNameAndTransactionType("Freelance", incomeType)) {
            categoryRepository.save(new Category("Freelance", incomeType));
        }
        if (!categoryRepository.existsByCategoryNameAndTransactionType("Investment", incomeType)) {
            categoryRepository.save(new Category("Investment", incomeType));
        }

        // Expense categories
        if (!categoryRepository.existsByCategoryNameAndTransactionType("Food", expenseType)) {
            categoryRepository.save(new Category("Food", expenseType));
        }
        if (!categoryRepository.existsByCategoryNameAndTransactionType("Transportation", expenseType)) {
            categoryRepository.save(new Category("Transportation", expenseType));
        }
        if (!categoryRepository.existsByCategoryNameAndTransactionType("Shopping", expenseType)) {
            categoryRepository.save(new Category("Shopping", expenseType));
        }
        if (!categoryRepository.existsByCategoryNameAndTransactionType("Entertainment", expenseType)) {
            categoryRepository.save(new Category("Entertainment", expenseType));
        }
        if (!categoryRepository.existsByCategoryNameAndTransactionType("Bills", expenseType)) {
            categoryRepository.save(new Category("Bills", expenseType));
        }
    }
}