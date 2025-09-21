package com.fullStack.expenseTracker.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.fullStack.expenseTracker.dto.request.TransactionRequest;
import com.fullStack.expenseTracker.dto.response.MessageResponse;
import com.fullStack.expenseTracker.models.Category;
import com.fullStack.expenseTracker.models.Transaction;
import com.fullStack.expenseTracker.models.User;
import com.fullStack.expenseTracker.repositories.CategoryRepository;
import com.fullStack.expenseTracker.repositories.TransactionRepository;
import com.fullStack.expenseTracker.repositories.UserRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/transaction")
public class TransactionController {

    @Autowired
    private TransactionRepository transactionRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @PostMapping("/new")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public ResponseEntity<?> createTransaction(@RequestBody TransactionRequest request) {
        try {
            Optional<User> userOpt = userRepository.findByEmail(request.getUserEmail());
            if (!userOpt.isPresent()) {
                return ResponseEntity.badRequest().body(new MessageResponse("User not found"));
            }

            Optional<Category> categoryOpt = categoryRepository.findById(request.getCategoryId());
            if (!categoryOpt.isPresent()) {
                return ResponseEntity.badRequest().body(new MessageResponse("Category not found"));
            }

            Transaction transaction = new Transaction();
            transaction.setUser(userOpt.get());
            transaction.setCategory(categoryOpt.get());
            transaction.setAmount(BigDecimal.valueOf(request.getAmount()));
            transaction.setDescription(request.getDescription());
            transaction.setDate(LocalDate.parse(request.getDate()));

            transactionRepository.save(transaction);

            return ResponseEntity.ok(new MessageResponse("Transaction created successfully"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new MessageResponse("Error creating transaction: " + e.getMessage()));
        }
    }

    @GetMapping("/getByUser")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public ResponseEntity<?> getTransactionsByUser(
            @RequestParam String email,
            @RequestParam(defaultValue = "0") int pageNumber,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(defaultValue = "") String searchKey,
            @RequestParam(defaultValue = "transactionId") String sortField,
            @RequestParam(defaultValue = "desc") String sortDirec,
            @RequestParam(required = false) Long transactionType) {

        try {
            Optional<User> userOpt = userRepository.findByEmail(email);
            if (!userOpt.isPresent()) {
                return ResponseEntity.badRequest().body(new MessageResponse("User not found"));
            }

            Sort sort = sortDirec.equalsIgnoreCase("desc") ? 
                Sort.by(sortField).descending() : Sort.by(sortField).ascending();
            
            Pageable pageable = PageRequest.of(pageNumber, pageSize, sort);
            
            Page<Transaction> transactions;
            
            if (!searchKey.isEmpty()) {
                transactions = transactionRepository.findByUserAndSearchKey(userOpt.get(), searchKey, pageable);
            } else if (transactionType != null) {
                transactions = transactionRepository.findByUserAndTransactionType(userOpt.get(), transactionType, pageable);
            } else {
                transactions = transactionRepository.findByUser(userOpt.get(), pageable);
            }

            return ResponseEntity.ok(transactions);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new MessageResponse("Error fetching transactions: " + e.getMessage()));
        }
    }

    @GetMapping("/getById")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public ResponseEntity<?> getTransactionById(@RequestParam Long id) {
        try {
            Optional<Transaction> transactionOpt = transactionRepository.findById(id);
            if (!transactionOpt.isPresent()) {
                return ResponseEntity.badRequest().body(new MessageResponse("Transaction not found"));
            }

            return ResponseEntity.ok(transactionOpt.get());
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new MessageResponse("Error fetching transaction: " + e.getMessage()));
        }
    }

    @PutMapping("/update")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public ResponseEntity<?> updateTransaction(
            @RequestParam Long transactionId,
            @RequestBody TransactionRequest request) {
        try {
            Optional<Transaction> transactionOpt = transactionRepository.findById(transactionId);
            if (!transactionOpt.isPresent()) {
                return ResponseEntity.badRequest().body(new MessageResponse("Transaction not found"));
            }

            Optional<Category> categoryOpt = categoryRepository.findById(request.getCategoryId());
            if (!categoryOpt.isPresent()) {
                return ResponseEntity.badRequest().body(new MessageResponse("Category not found"));
            }

            Transaction transaction = transactionOpt.get();
            transaction.setCategory(categoryOpt.get());
            transaction.setAmount(BigDecimal.valueOf(request.getAmount()));
            transaction.setDescription(request.getDescription());
            transaction.setDate(LocalDate.parse(request.getDate()));

            transactionRepository.save(transaction);

            return ResponseEntity.ok(new MessageResponse("Transaction updated successfully"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new MessageResponse("Error updating transaction: " + e.getMessage()));
        }
    }

    @DeleteMapping("/delete")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public ResponseEntity<?> deleteTransaction(@RequestParam Long transactionId) {
        try {
            if (!transactionRepository.existsById(transactionId)) {
                return ResponseEntity.badRequest().body(new MessageResponse("Transaction not found"));
            }

            transactionRepository.deleteById(transactionId);
            return ResponseEntity.ok(new MessageResponse("Transaction deleted successfully"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new MessageResponse("Error deleting transaction: " + e.getMessage()));
        }
    }
}