package com.personalfinance.controller;

import com.personalfinance.entity.Budget;
import com.personalfinance.entity.User;
import com.personalfinance.entity.Category;
import com.personalfinance.service.BudgetService;
import com.personalfinance.service.CategoryService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Controller
@RequestMapping("/budgets")
public class BudgetController {

    @Autowired
    private BudgetService budgetService;

    @Autowired
    private CategoryService categoryService;

    @GetMapping
    public String listBudgets(@RequestParam(required = false) Integer year,
                             @RequestParam(required = false) Integer month,
                             Authentication authentication, Model model) {
        
        User user = (User) authentication.getPrincipal();
        
        List<Budget> budgets;
        if (year != null || month != null) {
            budgets = budgetService.findWithFilters(user, year, month);
        } else {
            budgets = budgetService.findByUser(user);
        }
        
        // Calculate spending data for each budget
        Map<Long, Map<String, Object>> budgetSpendingData = new HashMap<>();
        for (Budget budget : budgets) {
            Map<String, Object> spendingData = new HashMap<>();
            BigDecimal spentAmount = budgetService.getSpentAmount(budget);
            BigDecimal spentPercentage = budgetService.getSpentPercentage(budget);
            BigDecimal remainingAmount = budgetService.getRemainingAmount(budget);
            boolean isOverBudget = budgetService.isOverBudget(budget);
            boolean shouldAlert = budgetService.shouldAlert(budget);
            
            spendingData.put("spentAmount", spentAmount);
            spendingData.put("spentPercentage", spentPercentage);
            spendingData.put("remainingAmount", remainingAmount);
            spendingData.put("isOverBudget", isOverBudget);
            spendingData.put("shouldAlert", shouldAlert);
            
            budgetSpendingData.put(budget.getId(), spendingData);
        }
        
        model.addAttribute("budgets", budgets);
        model.addAttribute("budgetSpendingData", budgetSpendingData);
        model.addAttribute("selectedYear", year);
        model.addAttribute("selectedMonth", month);
        
        return "budgets/list";
    }

    @GetMapping("/new")
    public String newBudget(Model model) {
        Budget budget = new Budget();
        LocalDate now = LocalDate.now();
        budget.setMonth(now.getMonthValue());
        budget.setYear(now.getYear());
        
        model.addAttribute("budget", budget);
        model.addAttribute("expenseCategories", categoryService.getExpenseCategories());
        return "budgets/form";
    }

    @GetMapping("/{id}/edit")
    public String editBudget(@PathVariable Long id, Authentication authentication, Model model) {
        User user = (User) authentication.getPrincipal();
        Optional<Budget> budgetOpt = budgetService.findById(id);
        
        if (budgetOpt.isEmpty() || !budgetOpt.get().getUser().getId().equals(user.getId())) {
            return "redirect:/budgets?error=notfound";
        }
        
        model.addAttribute("budget", budgetOpt.get());
        model.addAttribute("expenseCategories", categoryService.getExpenseCategories());
        return "budgets/form";
    }

    @PostMapping
    public String saveBudget(@Valid @ModelAttribute Budget budget,
                            BindingResult result, Authentication authentication,
                            RedirectAttributes redirectAttributes, Model model) {
        
        if (result.hasErrors()) {
            model.addAttribute("expenseCategories", categoryService.getExpenseCategories());
            return "budgets/form";
        }

        try {
            User user = (User) authentication.getPrincipal();
            budget.setUser(user);
            
            if (budget.getId() == null) {
                budgetService.createBudget(budget);
                redirectAttributes.addFlashAttribute("successMessage", "Budget created successfully!");
            } else {
                // Update existing budget - verify ownership
                Optional<Budget> existingOpt = budgetService.findById(budget.getId());
                if (existingOpt.isEmpty() || !existingOpt.get().getUser().getId().equals(user.getId())) {
                    redirectAttributes.addFlashAttribute("errorMessage", "Budget not found!");
                    return "redirect:/budgets";
                }
                
                budgetService.updateBudget(budget);
                redirectAttributes.addFlashAttribute("successMessage", "Budget updated successfully!");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error saving budget: " + e.getMessage());
            model.addAttribute("expenseCategories", categoryService.getExpenseCategories());
            return "budgets/form";
        }

        return "redirect:/budgets";
    }

    @PostMapping("/{id}/delete")
    public String deleteBudget(@PathVariable Long id, Authentication authentication,
                              RedirectAttributes redirectAttributes) {
        try {
            User user = (User) authentication.getPrincipal();
            Optional<Budget> budgetOpt = budgetService.findById(id);
            
            if (budgetOpt.isEmpty() || !budgetOpt.get().getUser().getId().equals(user.getId())) {
                redirectAttributes.addFlashAttribute("errorMessage", "Budget not found!");
                return "redirect:/budgets";
            }
            
            budgetService.deleteBudget(id);
            redirectAttributes.addFlashAttribute("successMessage", "Budget deleted successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error deleting budget: " + e.getMessage());
        }

        return "redirect:/budgets";
    }

    @GetMapping("/{id}")
    public String viewBudget(@PathVariable Long id, Authentication authentication, Model model) {
        User user = (User) authentication.getPrincipal();
        Optional<Budget> budgetOpt = budgetService.findById(id);
        
        if (budgetOpt.isEmpty() || !budgetOpt.get().getUser().getId().equals(user.getId())) {
            return "redirect:/budgets?error=notfound";
        }
        
        Budget budget = budgetOpt.get();
        model.addAttribute("budget", budget);
        model.addAttribute("spentAmount", budgetService.getSpentAmount(budget));
        model.addAttribute("remainingAmount", budgetService.getRemainingAmount(budget));
        model.addAttribute("spentPercentage", budgetService.getSpentPercentage(budget));
        model.addAttribute("isOverBudget", budgetService.isOverBudget(budget));
        model.addAttribute("shouldAlert", budgetService.shouldAlert(budget));
        
        return "budgets/view";
    }
}