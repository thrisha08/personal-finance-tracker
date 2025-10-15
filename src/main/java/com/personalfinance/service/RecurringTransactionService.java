package com.personalfinance.service;

import com.personalfinance.entity.RecurringTransaction;
import com.personalfinance.entity.Transaction;
import com.personalfinance.entity.User;
import com.personalfinance.repository.RecurringTransactionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class RecurringTransactionService {

    @Autowired
    private RecurringTransactionRepository recurringTransactionRepository;

    @Autowired
    private TransactionService transactionService;

    public RecurringTransaction createRecurringTransaction(RecurringTransaction recurringTransaction) {
        return recurringTransactionRepository.save(recurringTransaction);
    }

    public RecurringTransaction updateRecurringTransaction(RecurringTransaction recurringTransaction) {
        return recurringTransactionRepository.save(recurringTransaction);
    }

    public void deleteRecurringTransaction(Long id) {
        recurringTransactionRepository.deleteById(id);
    }

    public Optional<RecurringTransaction> findById(Long id) {
        return recurringTransactionRepository.findById(id);
    }

    public List<RecurringTransaction> findByUser(User user) {
        return recurringTransactionRepository.findByUserOrderByNextExecutionDateAsc(user);
    }

    public List<RecurringTransaction> findActiveByUser(User user) {
        return recurringTransactionRepository.findByUserAndIsActiveTrue(user);
    }

    public List<RecurringTransaction> findDueRecurringTransactions() {
        return recurringTransactionRepository.findDueRecurringTransactions(LocalDate.now());
    }

    public List<RecurringTransaction> findDueRecurringTransactionsByUser(User user) {
        return recurringTransactionRepository.findDueRecurringTransactionsByUser(user, LocalDate.now());
    }

    public void deactivateRecurringTransaction(Long id) {
        Optional<RecurringTransaction> recurringOpt = findById(id);
        if (recurringOpt.isPresent()) {
            RecurringTransaction recurring = recurringOpt.get();
            recurring.setActive(false);
            recurringTransactionRepository.save(recurring);
        }
    }

    // Process a single recurring transaction
    public Transaction processRecurringTransaction(RecurringTransaction recurringTransaction) {
        if (!recurringTransaction.shouldExecute()) {
            return null;
        }

        // Create the actual transaction
        Transaction transaction = new Transaction();
        transaction.setAmount(recurringTransaction.getAmount());
        transaction.setDescription(recurringTransaction.getDescription());
        transaction.setType(recurringTransaction.getType());
        transaction.setTransactionDate(LocalDate.now());
        transaction.setUser(recurringTransaction.getUser());
        transaction.setCategory(recurringTransaction.getCategory());
        transaction.setCurrency(recurringTransaction.getCurrency());
        transaction.setNotes("Generated from recurring transaction: " + recurringTransaction.getId());
        transaction.setRecurringTransaction(recurringTransaction);

        Transaction savedTransaction = transactionService.createTransaction(transaction);

        // Update next execution date
        recurringTransaction.setNextExecutionDate(recurringTransaction.calculateNextExecutionDate());
        recurringTransactionRepository.save(recurringTransaction);

        return savedTransaction;
    }

    // Scheduled method to process all due recurring transactions
    @Scheduled(cron = "0 0 1 * * ?") // Run daily at 1 AM
    public void processAllDueRecurringTransactions() {
        List<RecurringTransaction> dueTransactions = findDueRecurringTransactions();
        
        for (RecurringTransaction recurring : dueTransactions) {
            try {
                processRecurringTransaction(recurring);
                System.out.println("Processed recurring transaction: " + recurring.getId());
            } catch (Exception e) {
                System.err.println("Error processing recurring transaction " + recurring.getId() + ": " + e.getMessage());
            }
        }
    }

    // Manual processing for testing or immediate execution
    public int processUserRecurringTransactions(User user) {
        List<RecurringTransaction> dueTransactions = findDueRecurringTransactionsByUser(user);
        int processed = 0;
        
        for (RecurringTransaction recurring : dueTransactions) {
            try {
                Transaction transaction = processRecurringTransaction(recurring);
                if (transaction != null) {
                    processed++;
                }
            } catch (Exception e) {
                System.err.println("Error processing recurring transaction " + recurring.getId() + ": " + e.getMessage());
            }
        }
        
        return processed;
    }
}