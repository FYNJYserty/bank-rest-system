package org.example.bankrestsystem.repository;

import org.example.bankrestsystem.entity.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    
    @Query("SELECT t FROM Transaction t WHERE t.fromCard.id = :cardId OR t.toCard.id = :cardId")
    List<Transaction> findByCardId(@Param("cardId") Long cardId);
    
    @Query("SELECT t FROM Transaction t WHERE t.fromCard.userId = :userId OR t.toCard.userId = :userId")
    List<Transaction> findByUserId(@Param("userId") Long userId);
}

