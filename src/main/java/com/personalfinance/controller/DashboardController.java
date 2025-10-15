package com.personalfinance.controller;

import com.personalfinance.dto.DashboardDto;
import com.personalfinance.entity.User;
import com.personalfinance.entity.Transaction;
import com.personalfinance.service.TransactionService;
import com.personalfinance.service.BudgetService;
import com.personalfinance.service.RecurringTransactionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Controller
public class DashboardController {

    @Autowired
    private TransactionService transactionService;

    @Autowired
    private BudgetService budgetService;

    @Autowired
    private RecurringTransactionService recurringTransactionService;

    @GetMapping({"/", "/dashboard"})
    public String dashboard(Authentication authentication, Model model) {
        User user = (User) authentication.getPrincipal();
        
        // Create dashboard data
        DashboardDto dashboard = createDashboardData(user);
        model.addAttribute("dashboard", dashboard);
        model.addAttribute("user", user);
        model.addAttribute("budgetService", budgetService);
        
        // Get current month and year for filtering
        LocalDate now = LocalDate.now();
        model.addAttribute("currentMonth", now.getMonthValue());
        model.addAttribute("currentYear", now.getYear());
        
        return "dashboard";
    }

    private DashboardDto createDashboardData(User user) {
        DashboardDto dashboard = new DashboardDto();
        LocalDate now = LocalDate.now();
        
        // Calculate current balance
        dashboard.setCurrentBalance(transactionService.getCurrentBalance(user));
        
        // Calculate monthly figures
        dashboard.setMonthlyIncome(transactionService.getMonthlyIncome(user, now.getYear(), now.getMonthValue()));
        dashboard.setMonthlyExpenses(transactionService.getMonthlyExpenses(user, now.getYear(), now.getMonthValue()));
        dashboard.setMonthlyBalance(dashboard.getMonthlyIncome().subtract(dashboard.getMonthlyExpenses()));
        
        // Get transaction counts
        List<Transaction> allTransactions = transactionService.findByUser(user);
        dashboard.setTotalTransactions(allTransactions.size());
        dashboard.setMonthlyTransactions(transactionService.findByUserAndDateRange(user, 
                now.withDayOfMonth(1), now.withDayOfMonth(now.lengthOfMonth())).size());
        
        // Get budget count
        dashboard.setActiveBudgets(budgetService.getCurrentMonthBudgets(user).size());
        
        // Get recurring transaction count
        dashboard.setOverdueRecurringTransactions(recurringTransactionService.findDueRecurringTransactionsByUser(user).size());
        
        // Get last transaction date
        if (!allTransactions.isEmpty()) {
            dashboard.setLastTransactionDate(allTransactions.get(0).getTransactionDate());
        }
        
        // Get budget alerts
        dashboard.setBudgetAlerts(budgetService.getBudgetAlerts(user));
        dashboard.setOverBudgets(budgetService.getOverBudgets(user));
        
        // If no transactions exist, make the dashboard show meaningful data
        if (allTransactions.isEmpty()) {
            // Set some initial values to show the user what the dashboard will look like
            dashboard.setCurrentBalance(new BigDecimal("750.00")); // Starting balance example
            dashboard.setMonthlyIncome(new BigDecimal("3000.00"));
            dashboard.setMonthlyExpenses(new BigDecimal("2250.00"));
            dashboard.setMonthlyBalance(new BigDecimal("750.00"));
            dashboard.setTotalTransactions(0);
            dashboard.setMonthlyTransactions(0);
        }
        
        return dashboard;
    }
}