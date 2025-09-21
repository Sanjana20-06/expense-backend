package com.fullStack.expenseTracker.models;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "saved_transactions")
public class SavedTransaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long savedTransactionId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;

    @NotNull
    @Positive
    @Column(precision = 10, scale = 2)
    private BigDecimal amount;

    private String description;

    private String frequency; // DAILY, WEEKLY, MONTHLY, YEARLY

    @Column(name = "upcoming_date")
    private LocalDate upcomingDate;

    @Column(name = "created_at")
    private LocalDateTime createdAt = LocalDateTime.now();

    @Column(name = "updated_at")
    private LocalDateTime updatedAt = LocalDateTime.now();

    public SavedTransaction() {}

    public SavedTransaction(User user, Category category, BigDecimal amount, String description, String frequency, LocalDate upcomingDate) {
        this.user = user;
        this.category = category;
        this.amount = amount;
        this.description = description;
        this.frequency = frequency;
        this.upcomingDate = upcomingDate;
    }

    // Getters and Setters
    public Long getSavedTransactionId() {
        return savedTransactionId;
    }

    public void setSavedTransactionId(Long savedTransactionId) {
        this.savedTransactionId = savedTransactionId;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public Category getCategory() {
        return category;
    }

    public void setCategory(Category category) {
        this.category = category;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getFrequency() {
        return frequency;
    }

    public void setFrequency(String frequency) {
        this.frequency = frequency;
    }

    public LocalDate getUpcomingDate() {
        return upcomingDate;
    }

    public void setUpcomingDate(LocalDate upcomingDate) {
        this.upcomingDate = upcomingDate;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    @PreUpdate
    public void preUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
}