package com.spendwise.spendwise.controller;

import com.spendwise.spendwise.entity.Category;
import com.spendwise.spendwise.security.CustomUserDetails;
import com.spendwise.spendwise.service.CategoryService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/categories")
public class CategoryController {

    private final CategoryService categoryService;

    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    private Long getCurrentUserId(Authentication authentication) {
        CustomUserDetails userDetails =
                (CustomUserDetails) authentication.getPrincipal();

        return userDetails.getId();
    }

    @GetMapping
    public List<Category> getAll(Authentication authentication) {
        return categoryService.getAll(getCurrentUserId(authentication));
    }

    @PostMapping
    public ResponseEntity<Category> create(
            @Valid @RequestBody Category category,
            Authentication authentication) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(categoryService.create(category, getCurrentUserId(authentication)));
    }

    @PutMapping("/{id}")
    public Category update(
            @PathVariable Long id,
            @Valid @RequestBody Category category,
            Authentication authentication) {

        return categoryService.update(id, category, getCurrentUserId(authentication));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @PathVariable Long id,
            Authentication authentication) {

        categoryService.delete(id, getCurrentUserId(authentication));
        return ResponseEntity.noContent().build();
    }
}