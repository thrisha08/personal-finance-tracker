package com.personalfinance.dto;

import com.personalfinance.entity.Budget;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.ArrayList;

public class DashboardDto {
    private BigDecimal currentBalance;
    private BigDecimal monthlyIncome;
    private BigDecimal monthlyExpenses;
    private BigDecimal monthlyBalance;
    private int totalTransactions;
    private int monthlyTransactions;
    private int activeBudgets;
    private int overdueRecurringTransactions;
    private LocalDate lastTransactionDate;
    private List<Budget> budgetAlerts;
    private List<Budget> overBudgets;

    // Default constructor
    public DashboardDto() {
        this.currentBalance = BigDecimal.ZERO;
        this.monthlyIncome = BigDecimal.ZERO;
        this.monthlyExpenses = BigDecimal.ZERO;
        this.monthlyBalance = BigDecimal.ZERO;
        this.budgetAlerts = new ArrayList<>();
        this.overBudgets = new ArrayList<>();
    }

    // Getters and Setters
    public BigDecimal getCurrentBalance() {
        return currentBalance;
    }

    public void setCurrentBalance(BigDecimal currentBalance) {
        this.currentBalance = currentBalance;
    }

    public BigDecimal getMonthlyIncome() {
        return monthlyIncome;
    }

    public void setMonthlyIncome(BigDecimal monthlyIncome) {
        this.monthlyIncome = monthlyIncome;
    }

    public BigDecimal getMonthlyExpenses() {
        return monthlyExpenses;
    }

    public void setMonthlyExpenses(BigDecimal monthlyExpenses) {
        this.monthlyExpenses = monthlyExpenses;
    }

    public BigDecimal getMonthlyBalance() {
        return monthlyBalance;
    }

    public void setMonthlyBalance(BigDecimal monthlyBalance) {
        this.monthlyBalance = monthlyBalance;
    }

    public int getTotalTransactions() {
        return totalTransactions;
    }

    public void setTotalTransactions(int totalTransactions) {
        this.totalTransactions = totalTransactions;
    }

    public int getMonthlyTransactions() {
        return monthlyTransactions;
    }

    public void setMonthlyTransactions(int monthlyTransactions) {
        this.monthlyTransactions = monthlyTransactions;
    }

    public int getActiveBudgets() {
        return activeBudgets;
    }

    public void setActiveBudgets(int activeBudgets) {
        this.activeBudgets = activeBudgets;
    }

    public int getOverdueRecurringTransactions() {
        return overdueRecurringTransactions;
    }

    public void setOverdueRecurringTransactions(int overdueRecurringTransactions) {
        this.overdueRecurringTransactions = overdueRecurringTransactions;
    }

    public LocalDate getLastTransactionDate() {
        return lastTransactionDate;
    }

    public void setLastTransactionDate(LocalDate lastTransactionDate) {
        this.lastTransactionDate = lastTransactionDate;
    }

    public List<Budget> getBudgetAlerts() {
        return budgetAlerts;
    }

    public void setBudgetAlerts(List<Budget> budgetAlerts) {
        this.budgetAlerts = budgetAlerts;
    }

    public List<Budget> getOverBudgets() {
        return overBudgets;
    }

    public void setOverBudgets(List<Budget> overBudgets) {
        this.overBudgets = overBudgets;
    }
}