package com.personalfinance.repository;

import com.personalfinance.entity.RecurringTransaction;
import com.personalfinance.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface RecurringTransactionRepository extends JpaRepository<RecurringTransaction, Long> {
    
    List<RecurringTransaction> findByUserOrderByNextExecutionDateAsc(User user);
    
    List<RecurringTransaction> findByUserAndIsActiveTrue(User user);
    
    @Query("SELECT r FROM RecurringTransaction r WHERE r.isActive = true AND " +
           "r.nextExecutionDate <= :date AND " +
           "(r.endDate IS NULL OR r.endDate >= :date)")
    List<RecurringTransaction> findDueRecurringTransactions(@Param("date") LocalDate date);
    
    @Query("SELECT r FROM RecurringTransaction r WHERE r.user = :user AND r.isActive = true AND " +
           "r.nextExecutionDate <= :date AND " +
           "(r.endDate IS NULL OR r.endDate >= :date)")
    List<RecurringTransaction> findDueRecurringTransactionsByUser(@Param("user") User user, @Param("date") LocalDate date);
}