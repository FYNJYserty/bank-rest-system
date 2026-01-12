package org.example.bankrestsystem.repository;

import org.example.bankrestsystem.entity.Card;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface CardRepository extends JpaRepository<Card, Long> {
    
    List<Card> findByUserId(Long userId);
    
    Page<Card> findByUserId(Long userId, Pageable pageable);
    
    @Query("SELECT c FROM Card c WHERE c.userId = :userId AND " +
           "(LOWER(c.cardholderName) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(c.cardholderSurname) LIKE LOWER(CONCAT('%', :search, '%')))")
    Page<Card> findByUserIdAndSearch(@Param("userId") Long userId, 
                                      @Param("search") String search, 
                                      Pageable pageable);
    
    @Query("SELECT c FROM Card c WHERE c.userId = :userId AND c.status = :status")
    Page<Card> findByUserIdAndStatus(@Param("userId") Long userId, 
                                      @Param("status") String status, 
                                      Pageable pageable);
    
    @Query("SELECT c FROM Card c WHERE c.userId = :userId AND c.status = :status AND " +
           "(LOWER(c.cardholderName) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(c.cardholderSurname) LIKE LOWER(CONCAT('%', :search, '%')))")
    Page<Card> findByUserIdAndStatusAndSearch(@Param("userId") Long userId, 
                                               @Param("status") String status,
                                               @Param("search") String search, 
                                               Pageable pageable);
    
    Optional<Card> findByIdAndUserId(Long id, Long userId);
    
    @Query("SELECT c FROM Card c WHERE " +
           "(:status IS NULL OR :status = '' OR c.status = :status) AND " +
           "(:search IS NULL OR :search = '' OR LOWER(c.cardholderName) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(c.cardholderSurname) LIKE LOWER(CONCAT('%', :search, '%')))")
    Page<Card> findAllWithFilters(@Param("status") String status,
                                   @Param("search") String search,
                                   Pageable pageable);
}
