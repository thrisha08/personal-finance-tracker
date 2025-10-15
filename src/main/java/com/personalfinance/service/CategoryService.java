package com.personalfinance.service;

import com.personalfinance.entity.Category;
import com.personalfinance.repository.CategoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class CategoryService {

    @Autowired
    private CategoryRepository categoryRepository;

    public Category createCategory(Category category) {
        if (categoryRepository.existsByName(category.getName())) {
            throw new RuntimeException("Category with this name already exists");
        }
        return categoryRepository.save(category);
    }

    public Category updateCategory(Category category) {
        return categoryRepository.save(category);
    }

    public void deleteCategory(Long id) {
        categoryRepository.deleteById(id);
    }

    public Optional<Category> findById(Long id) {
        return categoryRepository.findById(id);
    }

    public Optional<Category> findByName(String name) {
        return categoryRepository.findByName(name);
    }

    public List<Category> findAll() {
        return categoryRepository.findAll();
    }

    public List<Category> findByType(Category.CategoryType type) {
        return categoryRepository.findByType(type);
    }

    public List<Category> findByTypeOrBoth(Category.CategoryType type) {
        return categoryRepository.findByTypeOrBoth(type);
    }

    public List<Category> findDefaultCategories() {
        return categoryRepository.findByIsDefaultTrue();
    }

    public boolean existsByName(String name) {
        return categoryRepository.existsByName(name);
    }

    // Utility methods
    public List<Category> getIncomeCategories() {
        return findByTypeOrBoth(Category.CategoryType.INCOME);
    }

    public List<Category> getExpenseCategories() {
        return findByTypeOrBoth(Category.CategoryType.EXPENSE);
    }
}