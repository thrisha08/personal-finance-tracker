package com.personalfinance.controller;

import com.personalfinance.entity.Transaction;
import com.personalfinance.entity.User;
import com.personalfinance.entity.Category;
import com.personalfinance.entity.Budget;
import com.personalfinance.service.TransactionService;
import com.personalfinance.service.CategoryService;
import com.personalfinance.service.BudgetService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import java.time.LocalDate;
import java.util.Optional;

@Controller
@RequestMapping("/transactions")
public class TransactionController {

    @Autowired
    private TransactionService transactionService;

    @Autowired
    private CategoryService categoryService;

    @Autowired
    private BudgetService budgetService;

    @GetMapping
    public String listTransactions(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(required = false) String description,
            Authentication authentication, Model model) {
        
        User user = (User) authentication.getPrincipal();
        Pageable pageable = PageRequest.of(page, size);
        
        Transaction.TransactionType transactionType = null;
        if (type != null && !type.isEmpty()) {
            try {
                transactionType = Transaction.TransactionType.valueOf(type.toUpperCase());
            } catch (IllegalArgumentException e) {
                // Invalid type, ignore
            }
        }
        
        Category category = null;
        if (categoryId != null) {
            Optional<Category> categoryOpt = categoryService.findById(categoryId);
            if (categoryOpt.isPresent()) {
                category = categoryOpt.get();
            }
        }
        
        Page<Transaction> transactions = transactionService.findWithFilters(
                user, transactionType, category, startDate, endDate, description, pageable);
        
        model.addAttribute("transactions", transactions);
        model.addAttribute("categories", categoryService.findAll());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", transactions.getTotalPages());
        model.addAttribute("totalElements", transactions.getTotalElements());
        
        // Filter parameters for form
        model.addAttribute("selectedType", type);
        model.addAttribute("selectedCategoryId", categoryId);
        model.addAttribute("startDate", startDate);
        model.addAttribute("endDate", endDate);
        model.addAttribute("description", description);
        
        return "transactions/list";
    }

    @GetMapping("/new")
    public String newTransaction(Model model) {
        model.addAttribute("transaction", new Transaction());
        model.addAttribute("incomeCategories", categoryService.getIncomeCategories());
        model.addAttribute("expenseCategories", categoryService.getExpenseCategories());
        return "transactions/form";
    }

    @GetMapping("/{id}/edit")
    public String editTransaction(@PathVariable Long id, Authentication authentication, Model model) {
        User user = (User) authentication.getPrincipal();
        Optional<Transaction> transactionOpt = transactionService.findById(id);
        
        if (transactionOpt.isEmpty() || !transactionOpt.get().getUser().getId().equals(user.getId())) {
            return "redirect:/transactions?error=notfound";
        }
        
        model.addAttribute("transaction", transactionOpt.get());
        model.addAttribute("incomeCategories", categoryService.getIncomeCategories());
        model.addAttribute("expenseCategories", categoryService.getExpenseCategories());
        return "transactions/form";
    }

    @PostMapping
    public String saveTransaction(@Valid @ModelAttribute Transaction transaction,
                                 BindingResult result, Authentication authentication,
                                 RedirectAttributes redirectAttributes, Model model) {
        
        if (result.hasErrors()) {
            model.addAttribute("incomeCategories", categoryService.getIncomeCategories());
            model.addAttribute("expenseCategories", categoryService.getExpenseCategories());
            return "transactions/form";
        }

        try {
            User user = (User) authentication.getPrincipal();
            
            if (transaction.getId() == null) {
                // New transaction
                transaction.setUser(user);
                transactionService.createTransaction(transaction);
                redirectAttributes.addFlashAttribute("successMessage", "Transaction created successfully!");
            } else {
                // Update existing transaction - verify ownership
                Optional<Transaction> existingOpt = transactionService.findById(transaction.getId());
                if (existingOpt.isEmpty() || !existingOpt.get().getUser().getId().equals(user.getId())) {
                    redirectAttributes.addFlashAttribute("errorMessage", "Transaction not found!");
                    return "redirect:/transactions";
                }
                
                transaction.setUser(user);
                transactionService.updateTransaction(transaction);
                redirectAttributes.addFlashAttribute("successMessage", "Transaction updated successfully!");
            }
            
            // Check for budget alerts after saving expense transactions
            if (transaction.getType() == Transaction.TransactionType.EXPENSE) {
                checkBudgetAlerts(user, transaction, redirectAttributes);
            }
            
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error saving transaction: " + e.getMessage());
        }

        return "redirect:/transactions";
    }

    @PostMapping("/{id}/delete")
    public String deleteTransaction(@PathVariable Long id, Authentication authentication,
                                   RedirectAttributes redirectAttributes) {
        try {
            User user = (User) authentication.getPrincipal();
            Optional<Transaction> transactionOpt = transactionService.findById(id);
            
            if (transactionOpt.isEmpty() || !transactionOpt.get().getUser().getId().equals(user.getId())) {
                redirectAttributes.addFlashAttribute("errorMessage", "Transaction not found!");
                return "redirect:/transactions";
            }
            
            transactionService.deleteTransaction(id);
            redirectAttributes.addFlashAttribute("successMessage", "Transaction deleted successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error deleting transaction: " + e.getMessage());
        }

        return "redirect:/transactions";
    }
    
    private void checkBudgetAlerts(User user, Transaction transaction, RedirectAttributes redirectAttributes) {
        LocalDate transactionDate = transaction.getTransactionDate();
        
        // Find budget for this category and month
        Optional<Budget> budgetOpt = budgetService.findByUserAndCategoryAndPeriod(
                user, transaction.getCategory(), transactionDate.getYear(), transactionDate.getMonthValue());
        
        if (budgetOpt.isPresent()) {
            Budget budget = budgetOpt.get();
            BigDecimal spentAmount = budgetService.getSpentAmount(budget);
            BigDecimal budgetAmount = budget.getAmount();
            
            if (budgetService.isOverBudget(budget)) {
                redirectAttributes.addFlashAttribute("budgetWarning", 
                    "⚠️ Budget exceeded for " + budget.getCategory().getName() + "! " +
                    "Spent: $" + spentAmount + " / Budget: $" + budgetAmount);
            } else if (budgetService.shouldAlert(budget)) {
                BigDecimal percentage = budgetService.getSpentPercentage(budget);
                redirectAttributes.addFlashAttribute("budgetAlert", 
                    "💡 Budget alert for " + budget.getCategory().getName() + ": " +
                    percentage.intValue() + "% used ($" + spentAmount + " / $" + budgetAmount + ")");
            }
        }
    }

    @GetMapping("/{id}")
    public String viewTransaction(@PathVariable Long id, Authentication authentication, Model model) {
        User user = (User) authentication.getPrincipal();
        Optional<Transaction> transactionOpt = transactionService.findById(id);
        
        if (transactionOpt.isEmpty() || !transactionOpt.get().getUser().getId().equals(user.getId())) {
            return "redirect:/transactions?error=notfound";
        }
        
        model.addAttribute("transaction", transactionOpt.get());
        return "transactions/view";
    }
}