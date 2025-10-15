package com.personalfinance.controller;

import com.personalfinance.entity.Transaction;
import com.personalfinance.entity.User;
import com.personalfinance.service.TransactionService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardApiController {

    @Autowired
    private TransactionService transactionService;

    @GetMapping("/chart-data")
    public ResponseEntity<Map<String, Object>> getChartData(
            @RequestParam(defaultValue = "6") int months,
            Authentication authentication) {
        
        User user = (User) authentication.getPrincipal();
        Map<String, Object> chartData = new HashMap<>();
        
        // Check if user has any transactions at all
        List<Transaction> allTransactions = transactionService.findByUser(user);
        boolean hasTransactions = !allTransactions.isEmpty();
        
        // Monthly income/expense trends
        List<Object[]> incomeData = transactionService.getMonthlyTotals(user, Transaction.TransactionType.INCOME);
        List<Object[]> expenseData = transactionService.getMonthlyTotals(user, Transaction.TransactionType.EXPENSE);
        
        chartData.put("incomeData", incomeData);
        chartData.put("expenseData", expenseData);
        
        // Category-wise expense distribution for current month
        LocalDate now = LocalDate.now();
        LocalDate startDate = now.withDayOfMonth(1);
        LocalDate endDate = now.withDayOfMonth(now.lengthOfMonth());
        
        List<Object[]> categoryData = transactionService.getCategoryTotals(
                user, Transaction.TransactionType.EXPENSE, startDate, endDate);
        
        chartData.put("categoryData", categoryData);
        chartData.put("hasRealData", hasTransactions);
        
        // Debug logging
        System.out.println("Category data size: " + categoryData.size());
        for (Object[] item : categoryData) {
            System.out.println("Category: " + item[0] + ", Amount: " + item[1]);
        }
        
        return ResponseEntity.ok(chartData);
    }

    @GetMapping("/category-chart-data")
    public ResponseEntity<Map<String, Object>> getCategoryChartData(Authentication authentication) {
        User user = (User) authentication.getPrincipal();
        Map<String, Object> chartData = new HashMap<>();
        
        // Check if user has any transactions at all
        List<Transaction> allTransactions = transactionService.findByUser(user);
        boolean hasTransactions = !allTransactions.isEmpty();
        
        // Get ALL TIME category-wise income and expense data (not just current month)
        List<Object[]> incomeByCategory = transactionService.getCategoryTotalsAllTime(
                user, Transaction.TransactionType.INCOME);
        List<Object[]> expenseByCategory = transactionService.getCategoryTotalsAllTime(
                user, Transaction.TransactionType.EXPENSE);
        

        
        chartData.put("incomeByCategory", incomeByCategory);
        chartData.put("expenseByCategory", expenseByCategory);
        chartData.put("hasRealData", hasTransactions);
        
        return ResponseEntity.ok(chartData);
    }

    @GetMapping("/summary")
    public ResponseEntity<Map<String, Object>> getSummary(Authentication authentication) {
        User user = (User) authentication.getPrincipal();
        Map<String, Object> summary = new HashMap<>();
        
        LocalDate now = LocalDate.now();
        
        // Current balance
        BigDecimal currentBalance = transactionService.getCurrentBalance(user);
        summary.put("currentBalance", currentBalance);
        
        // Monthly figures
        BigDecimal monthlyIncome = transactionService.getMonthlyIncome(user, now.getYear(), now.getMonthValue());
        BigDecimal monthlyExpenses = transactionService.getMonthlyExpenses(user, now.getYear(), now.getMonthValue());
        
        summary.put("monthlyIncome", monthlyIncome);
        summary.put("monthlyExpenses", monthlyExpenses);
        summary.put("monthlyBalance", monthlyIncome.subtract(monthlyExpenses));
        
        // Transaction counts
        LocalDate startDate = now.withDayOfMonth(1);
        LocalDate endDate = now.withDayOfMonth(now.lengthOfMonth());
        
        List<Transaction> allTransactions = transactionService.findByUser(user);
        List<Transaction> monthlyTransactions = transactionService.findByUserAndDateRange(
                user, startDate, endDate);
        
        summary.put("totalTransactions", allTransactions.size());
        summary.put("monthlyTransactions", monthlyTransactions.size());
        
        return ResponseEntity.ok(summary);
    }

    @GetMapping("/recent-transactions")
    public ResponseEntity<List<Transaction>> getRecentTransactions(
            @RequestParam(defaultValue = "10") int limit,
            Authentication authentication) {
        
        User user = (User) authentication.getPrincipal();
        List<Transaction> transactions = transactionService.findByUser(user);
        
        // Limit the results
        if (transactions.size() > limit) {
            transactions = transactions.subList(0, limit);
        }
        
        return ResponseEntity.ok(transactions);
    }
}