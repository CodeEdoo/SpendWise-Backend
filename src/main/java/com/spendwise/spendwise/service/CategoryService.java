package com.spendwise.spendwise.service;

import com.spendwise.spendwise.entity.Category;
import com.spendwise.spendwise.entity.User;
import com.spendwise.spendwise.repository.CategoryRepository;
import com.spendwise.spendwise.repository.TransactionRepository;
import com.spendwise.spendwise.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final TransactionRepository transactionRepository;
    private final UserRepository userRepository;

    public CategoryService(CategoryRepository categoryRepository,
                           TransactionRepository transactionRepository,
                           UserRepository userRepository) {
        this.categoryRepository = categoryRepository;
        this.transactionRepository = transactionRepository;
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public List<Category> getAll(Long userId) {
        return categoryRepository.findByUserIdOrderByTypeAscNameAsc(userId);
    }

    @Transactional
    public Category create(Category input, Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
        String name = input.getName().trim();

        if (categoryRepository.existsByUserIdAndNameIgnoreCaseAndType(userId, name, input.getType())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Category '" + name + "' already exists for type " + input.getType());
        }

        Category c = new Category(name, input.getType(), user);
        return categoryRepository.save(c);
    }

    @Transactional
    public Category update(Long id, Category input, Long userId) {
        Category c = findOwned(id, userId);
        String name = input.getName().trim();

        // Changing the type is not allowed if transactions already use this category
        if (c.getType() != input.getType() && transactionRepository.existsByCategoryId(id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Cannot change the type of a category that has transactions");
        }
        if (categoryRepository.existsByUserIdAndNameIgnoreCaseAndTypeAndIdNot(
                userId, name, input.getType(), id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Category '" + name + "' already exists for type " + input.getType());
        }

        c.setName(name);
        c.setType(input.getType());
        return categoryRepository.save(c);
    }

    @Transactional
    public void delete(Long id, Long userId) {
        Category c = findOwned(id, userId);
        if (transactionRepository.existsByCategoryId(id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Cannot delete a category that is used by transactions");
        }
        categoryRepository.delete(c);
    }

    private Category findOwned(Long id, Long userId) {
        return categoryRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Category not found with id " + id));
    }
}