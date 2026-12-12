package com.spendwise.spendwise.repository;

import com.spendwise.spendwise.entity.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    @Query("SELECT t FROM Transaction t JOIN FETCH t.category " +
            "WHERE t.user.id = :userId ORDER BY t.transactionDate DESC, t.id DESC")
    List<Transaction> findAllByUser(@Param("userId") Long userId);

    @Query("SELECT t FROM Transaction t JOIN FETCH t.category " +
            "WHERE t.id = :id AND t.user.id = :userId")
    Optional<Transaction> findByIdAndUser(@Param("id") Long id, @Param("userId") Long userId);

    boolean existsByCategoryId(Long categoryId);
}