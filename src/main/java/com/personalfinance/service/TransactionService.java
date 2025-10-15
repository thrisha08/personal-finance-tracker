package com.personalfinance.service;

import com.personalfinance.entity.Transaction;
import com.personalfinance.entity.User;
import com.personalfinance.entity.Category;
import com.personalfinance.repository.TransactionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class TransactionService {

    @Autowired
    private TransactionRepository transactionRepository;

    public Transaction createTransaction(Transaction transaction) {
        return transactionRepository.save(transaction);
    }

    public Transaction updateTransaction(Transaction transaction) {
        return transactionRepository.save(transaction);
    }

    public void deleteTransaction(Long id) {
        transactionRepository.deleteById(id);
    }

    public Optional<Transaction> findById(Long id) {
        return transactionRepository.findById(id);
    }

    public List<Transaction> findByUser(User user) {
        return transactionRepository.findByUserOrderByTransactionDateDesc(user);
    }

    public Page<Transaction> findByUser(User user, Pageable pageable) {
        return transactionRepository.findByUserOrderByTransactionDateDesc(user, pageable);
    }

    public List<Transaction> findByUserAndType(User user, Transaction.TransactionType type) {
        return transactionRepository.findByUserAndTypeOrderByTransactionDateDesc(user, type);
    }

    public List<Transaction> findByUserAndDateRange(User user, LocalDate startDate, LocalDate endDate) {
        return transactionRepository.findByUserAndTransactionDateBetweenOrderByTransactionDateDesc(user, startDate, endDate);
    }

    public List<Transaction> findByUserAndCategory(User user, Category category) {
        return transactionRepository.findByUserAndCategoryOrderByTransactionDateDesc(user, category);
    }

    public Page<Transaction> findWithFilters(User user, Transaction.TransactionType type, Category category,
                                           LocalDate startDate, LocalDate endDate, String description, Pageable pageable) {
        return transactionRepository.findByUserWithFilters(user, type, category, startDate, endDate, description, pageable);
    }

    public BigDecimal getTotalByUserAndType(User user, Transaction.TransactionType type) {
        BigDecimal total = transactionRepository.getTotalByUserAndType(user, type);
        return total != null ? total : BigDecimal.ZERO;
    }

    public BigDecimal getTotalByUserAndTypeAndDateRange(User user, Transaction.TransactionType type,
                                                       LocalDate startDate, LocalDate endDate) {
        BigDecimal total = transactionRepository.getTotalByUserAndTypeAndDateRange(user, type, startDate, endDate);
        return total != null ? total : BigDecimal.ZERO;
    }

    public BigDecimal getTotalByCategoryAndDateRange(User user, Category category,
                                                    LocalDate startDate, LocalDate endDate) {
        BigDecimal total = transactionRepository.getTotalByCategoryAndDateRange(user, category, startDate, endDate);
        return total != null ? total : BigDecimal.ZERO;
    }

    public BigDecimal getTotalByCategoryTypeAndDateRange(User user, Category category, Transaction.TransactionType type,
                                                       LocalDate startDate, LocalDate endDate) {
        BigDecimal total = transactionRepository.getTotalByCategoryTypeAndDateRange(user, category, type, startDate, endDate);
        return total != null ? total : BigDecimal.ZERO;
    }

    public List<Object[]> getCategoryTotals(User user, Transaction.TransactionType type,
                                          LocalDate startDate, LocalDate endDate) {
        return transactionRepository.getCategoryTotals(user, type, startDate, endDate);
    }

    public List<Object[]> getCategoryTotalsAllTime(User user, Transaction.TransactionType type) {
        return transactionRepository.getCategoryTotalsAllTime(user, type);
    }

    public List<Object[]> getMonthlyTotals(User user, Transaction.TransactionType type) {
        return transactionRepository.getMonthlyTotals(user, type);
    }

    // Utility methods for dashboard
    public BigDecimal getCurrentBalance(User user) {
        BigDecimal income = getTotalByUserAndType(user, Transaction.TransactionType.INCOME);
        BigDecimal expenses = getTotalByUserAndType(user, Transaction.TransactionType.EXPENSE);
        return income.subtract(expenses);
    }

    public BigDecimal getMonthlyIncome(User user, int year, int month) {
        LocalDate startDate = LocalDate.of(year, month, 1);
        LocalDate endDate = startDate.withDayOfMonth(startDate.lengthOfMonth());
        return getTotalByUserAndTypeAndDateRange(user, Transaction.TransactionType.INCOME, startDate, endDate);
    }

    public BigDecimal getMonthlyExpenses(User user, int year, int month) {
        LocalDate startDate = LocalDate.of(year, month, 1);
        LocalDate endDate = startDate.withDayOfMonth(startDate.lengthOfMonth());
        return getTotalByUserAndTypeAndDateRange(user, Transaction.TransactionType.EXPENSE, startDate, endDate);
    }

    public BigDecimal getMonthlyBalance(User user, int year, int month) {
        return getMonthlyIncome(user, year, month).subtract(getMonthlyExpenses(user, year, month));
    }
}