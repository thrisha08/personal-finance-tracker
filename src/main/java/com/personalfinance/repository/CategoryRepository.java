package com.personalfinance.repository;

import com.personalfinance.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CategoryRepository extends JpaRepository<Category, Long> {
    
    Optional<Category> findByName(String name);
    
    List<Category> findByType(Category.CategoryType type);
    
    List<Category> findByIsDefaultTrue();
    
    @Query("SELECT c FROM Category c WHERE c.type = :type OR c.type = 'BOTH'")
    List<Category> findByTypeOrBoth(Category.CategoryType type);
    
    boolean existsByName(String name);
}