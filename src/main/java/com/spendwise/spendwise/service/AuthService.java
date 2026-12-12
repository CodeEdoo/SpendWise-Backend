package com.spendwise.spendwise.service;

import com.spendwise.spendwise.dto.RegisterRequest;
import com.spendwise.spendwise.entity.Category;
import com.spendwise.spendwise.entity.TransactionType;
import com.spendwise.spendwise.entity.User;
import com.spendwise.spendwise.repository.CategoryRepository;
import com.spendwise.spendwise.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthService(
            UserRepository userRepository,
            CategoryRepository categoryRepository,
            PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.categoryRepository = categoryRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public User register(RegisterRequest request) {

        String email = request.getEmail().trim().toLowerCase();

        if (userRepository.existsByEmail(email)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Email is already registered"
            );
        }

        User user = new User(
                request.getName().trim(),
                email,
                passwordEncoder.encode(request.getPassword())
        );

        User savedUser = userRepository.save(user);

        List<Category> categories = new ArrayList<>();

        // Income Categories
        categories.add(new Category("Salary", TransactionType.INCOME, savedUser));
        categories.add(new Category("Freelance", TransactionType.INCOME, savedUser));
        categories.add(new Category("Investment", TransactionType.INCOME, savedUser));
        categories.add(new Category("Gift", TransactionType.INCOME, savedUser));
        categories.add(new Category("Other", TransactionType.INCOME, savedUser));

        // Expense Categories
        categories.add(new Category("Food", TransactionType.EXPENSE, savedUser));
        categories.add(new Category("Transportation", TransactionType.EXPENSE, savedUser));
        categories.add(new Category("Shopping", TransactionType.EXPENSE, savedUser));
        categories.add(new Category("Bills", TransactionType.EXPENSE, savedUser));
        categories.add(new Category("Entertainment", TransactionType.EXPENSE, savedUser));
        categories.add(new Category("Health", TransactionType.EXPENSE, savedUser));
        categories.add(new Category("Education", TransactionType.EXPENSE, savedUser));
        categories.add(new Category("Other", TransactionType.EXPENSE, savedUser));

        categoryRepository.saveAll(categories);

        return savedUser;
    }
}