package com.spendwise.spendwise.service;

import com.spendwise.spendwise.entity.Category;
import com.spendwise.spendwise.entity.Transaction;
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
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;

    public TransactionService(TransactionRepository transactionRepository,
                              CategoryRepository categoryRepository,
                              UserRepository userRepository) {
        this.transactionRepository = transactionRepository;
        this.categoryRepository = categoryRepository;
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public List<Transaction> getAll(Long userId) {
        return transactionRepository.findAllByUser(userId);
    }

    @Transactional(readOnly = true)
    public Transaction getById(Long id, Long userId) {
        return findOwned(id, userId);
    }

    @Transactional
    public Transaction create(Transaction input, Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> notFound("User not found"));
        Category category = findValidCategory(input, userId);

        Transaction t = new Transaction();   // new object: ignores any id/user sent by the client
        t.setUser(user);
        applyInput(t, input, category);
        return transactionRepository.save(t);
    }

    @Transactional
    public Transaction update(Long id, Transaction input, Long userId) {
        Transaction t = findOwned(id, userId);
        Category category = findValidCategory(input, userId);
        applyInput(t, input, category);
        return transactionRepository.save(t);
    }

    @Transactional
    public void delete(Long id, Long userId) {
        transactionRepository.delete(findOwned(id, userId));
    }

    // ---------- helpers ----------

    // Returns the transaction ONLY if it belongs to this user, otherwise 404
    private Transaction findOwned(Long id, Long userId) {
        return transactionRepository.findByIdAndUser(id, userId)
                .orElseThrow(() -> notFound("Transaction not found with id " + id));
    }

    // The category must belong to the same user AND match the transaction type
    private Category findValidCategory(Transaction input, Long userId) {
        if (input.getCategory() == null || input.getCategory().getId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "category.id is required");
        }
        Long categoryId = input.getCategory().getId();
        Category category = categoryRepository.findByIdAndUserId(categoryId, userId)
                .orElseThrow(() -> notFound("Category not found with id " + categoryId));
        if (category.getType() != input.getType()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Category '" + category.getName() + "' is " + category.getType()
                            + " and cannot be used for a " + input.getType() + " transaction");
        }
        return category;
    }

    // Copy ONLY the allowed fields (never id, user, createdAt)
    private void applyInput(Transaction t, Transaction input, Category category) {
        t.setTitle(input.getTitle().trim());
        t.setAmount(input.getAmount());
        t.setType(input.getType());
        t.setDescription(input.getDescription());
        t.setTransactionDate(input.getTransactionDate());
        t.setCategory(category);
    }

    private ResponseStatusException notFound(String message) {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, message);
    }
}