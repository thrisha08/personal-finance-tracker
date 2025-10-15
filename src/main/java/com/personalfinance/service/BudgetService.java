package com.personalfinance.service;

import com.personalfinance.entity.Budget;
import com.personalfinance.entity.User;
import com.personalfinance.entity.Category;
import com.personalfinance.entity.Transaction;
import com.personalfinance.repository.BudgetRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class BudgetService {

    @Autowired
    private BudgetRepository budgetRepository;

    @Autowired
    private TransactionService transactionService;

    //CRUD operations
    public Budget createBudget(Budget budget) {
        // Check if budget already exists for this user, category, year, and month
        Optional<Budget> existing = budgetRepository.findByUserAndCategoryAndYearAndMonth(
                budget.getUser(), budget.getCategory(), budget.getYear(), budget.getMonth());
        
        if (existing.isPresent()) {
            throw new RuntimeException("Budget already exists for this category and period");
        }
        
        return budgetRepository.save(budget);
    }

    public Budget updateBudget(Budget budget) {
        return budgetRepository.save(budget);
    }

    public void deleteBudget(Long id) {
        budgetRepository.deleteById(id);
    }

    public Optional<Budget> findById(Long id) {
        return budgetRepository.findById(id);
    }

    public List<Budget> findByUser(User user) {
        return budgetRepository.findByUserOrderByYearDescMonthDesc(user);
    }

    public List<Budget> findByUserAndPeriod(User user, Integer year, Integer month) {
        return budgetRepository.findByUserAndYearAndMonth(user, year, month);
    }

    public Optional<Budget> findByUserAndCategoryAndPeriod(User user, Category category, Integer year, Integer month) {
        return budgetRepository.findByUserAndCategoryAndYearAndMonth(user, category, year, month);
    }

    public List<Budget> findWithFilters(User user, Integer year, Integer month) {
        return budgetRepository.findByUserWithFilters(user, year, month);
    }

    public List<Budget> findByUserWithAlertsEnabled(User user) {
        return budgetRepository.findByUserAndAlertEnabledTrue(user);
    }

    // Budget analysis methods
    public BigDecimal getSpentAmount(Budget budget) {
        LocalDate startDate = LocalDate.of(budget.getYear(), budget.getMonth(), 1);
        LocalDate endDate = startDate.withDayOfMonth(startDate.lengthOfMonth());
        
        return transactionService.getTotalByCategoryTypeAndDateRange(
                budget.getUser(), budget.getCategory(), Transaction.TransactionType.EXPENSE, startDate, endDate);
    }

    public BigDecimal getRemainingAmount(Budget budget) {
        BigDecimal spent = getSpentAmount(budget);
        return budget.getAmount().subtract(spent);
    }

    public BigDecimal getSpentPercentage(Budget budget) {
        BigDecimal spent = getSpentAmount(budget);
        if (budget.getAmount().compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO;
        }
        return spent.divide(budget.getAmount(), 4, RoundingMode.HALF_UP).multiply(new BigDecimal("100"));
    }

    public boolean isOverBudget(Budget budget) {
        return getSpentAmount(budget).compareTo(budget.getAmount()) > 0;
    }

    public boolean shouldAlert(Budget budget) {
        if (!budget.isAlertEnabled()) {
            return false;
        }
        
        BigDecimal spent = getSpentAmount(budget);
        BigDecimal alertAmount = budget.getAlertAmount();
        
        return spent.compareTo(alertAmount) >= 0;
    }

    // Current month budget summary
    public List<Budget> getCurrentMonthBudgets(User user) {
        LocalDate now = LocalDate.now();
        return findByUserAndPeriod(user, now.getYear(), now.getMonthValue());
    }

    public BigDecimal getTotalBudgetAmount(User user, int year, int month) {
        List<Budget> budgets = findByUserAndPeriod(user, year, month);
        return budgets.stream()
                .map(Budget::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public BigDecimal getTotalSpentAmount(User user, int year, int month) {
        List<Budget> budgets = findByUserAndPeriod(user, year, month);
        return budgets.stream()
                .map(this::getSpentAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    // Budget alert methods
    public List<Budget> getBudgetAlerts(User user) {
        LocalDate now = LocalDate.now();
        List<Budget> currentBudgets = findByUserAndPeriod(user, now.getYear(), now.getMonthValue());
        
        return currentBudgets.stream()
                .filter(this::shouldAlert)
                .collect(java.util.stream.Collectors.toList());
    }

    public List<Budget> getOverBudgets(User user) {
        LocalDate now = LocalDate.now();
        List<Budget> currentBudgets = findByUserAndPeriod(user, now.getYear(), now.getMonthValue());
        
        return currentBudgets.stream()
                .filter(this::isOverBudget)
                .collect(java.util.stream.Collectors.toList());
    }
}