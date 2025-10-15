package com.personalfinance.config;

import com.personalfinance.entity.Category;
import com.personalfinance.entity.User;
import com.personalfinance.repository.CategoryRepository;
import com.personalfinance.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.DependsOn;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;

@Component
@DependsOn("passwordEncoder")
public class DataInitializer {

    @Autowired
    private CategoryRepository categoryRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;

    @PostConstruct
    public void init() {
        initializeDefaultCategories();
        initializeDefaultAdmin();
    }

    private void initializeDefaultCategories() {
        if (categoryRepository.count() == 0) {
            // Income categories
            categoryRepository.save(new Category("Salary", Category.CategoryType.INCOME, true));
            categoryRepository.save(new Category("Freelance", Category.CategoryType.INCOME, true));
            categoryRepository.save(new Category("Investment", Category.CategoryType.INCOME, true));
            categoryRepository.save(new Category("Other Income", Category.CategoryType.INCOME, true));

            // Expense categories
            categoryRepository.save(new Category("Food & Dining", Category.CategoryType.EXPENSE, true));
            categoryRepository.save(new Category("Transportation", Category.CategoryType.EXPENSE, true));
            categoryRepository.save(new Category("Shopping", Category.CategoryType.EXPENSE, true));
            categoryRepository.save(new Category("Entertainment", Category.CategoryType.EXPENSE, true));
            categoryRepository.save(new Category("Bills & Utilities", Category.CategoryType.EXPENSE, true));
            categoryRepository.save(new Category("Healthcare", Category.CategoryType.EXPENSE, true));
            categoryRepository.save(new Category("Education", Category.CategoryType.EXPENSE, true));
            categoryRepository.save(new Category("Travel", Category.CategoryType.EXPENSE, true));
            categoryRepository.save(new Category("Other Expenses", Category.CategoryType.EXPENSE, true));

            System.out.println("Default categories initialized");
        }
    }

    private void initializeDefaultAdmin() {
        try {
            if (!userRepository.existsByUsername("admin")) {
                User admin = new User();
                admin.setUsername("admin");
                admin.setEmail("admin@personalfinance.com");
                admin.setPassword(passwordEncoder.encode("admin123"));
                admin.setFirstName("System");
                admin.setLastName("Administrator");
                admin.setRole(User.Role.ADMIN);
                admin.setEnabled(true);
                admin.setAccountNonExpired(true);
                admin.setAccountNonLocked(true);
                admin.setCredentialsNonExpired(true);
                
                userRepository.save(admin);
                System.out.println("✅ Default admin user created: admin/admin123");
            } else {
                System.out.println("ℹ️  Admin user already exists");
            }
        } catch (Exception e) {
            System.err.println("❌ Error creating admin user: " + e.getMessage());
            e.printStackTrace();
        }
    }
}