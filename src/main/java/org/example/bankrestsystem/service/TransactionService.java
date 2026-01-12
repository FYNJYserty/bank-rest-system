package org.example.bankrestsystem.service;

import org.example.bankrestsystem.dto.TransferRequestDTO;
import org.example.bankrestsystem.entity.Card;
import org.example.bankrestsystem.entity.CardStatus;
import org.example.bankrestsystem.entity.Transaction;
import org.example.bankrestsystem.exception.InsufficientBalanceException;
import org.example.bankrestsystem.exception.InvalidCardStatusException;
import org.example.bankrestsystem.exception.ResourceNotFoundException;
import org.example.bankrestsystem.repository.CardRepository;
import org.example.bankrestsystem.repository.TransactionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

@Service
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final CardRepository cardRepository;

    public TransactionService(TransactionRepository transactionRepository, CardRepository cardRepository) {
        this.transactionRepository = transactionRepository;
        this.cardRepository = cardRepository;
    }

    @Transactional
    public Transaction transferBetweenOwnCards(TransferRequestDTO request, Long userId) {
        // Get cards
        Card fromCard = cardRepository.findByIdAndUserId(request.getFromCardId(), userId)
                .orElseThrow(() -> new ResourceNotFoundException("From card not found or does not belong to user"));
        
        Card toCard = cardRepository.findByIdAndUserId(request.getToCardId(), userId)
                .orElseThrow(() -> new ResourceNotFoundException("To card not found or does not belong to user"));

        // Validate cards are different
        if (fromCard.getId().equals(toCard.getId())) {
            throw new IllegalArgumentException("Cannot transfer to the same card");
        }

        // Validate card statuses
        if (CardStatus.BLOCKED.name().equals(fromCard.getStatus()) || 
            CardStatus.EXPIRED.name().equals(fromCard.getStatus())) {
            throw new InvalidCardStatusException("Cannot transfer from blocked or expired card");
        }

        if (CardStatus.BLOCKED.name().equals(toCard.getStatus()) || 
            CardStatus.EXPIRED.name().equals(toCard.getStatus())) {
            throw new InvalidCardStatusException("Cannot transfer to blocked or expired card");
        }

        // Validate balance
        BigDecimal amount = request.getAmount();
        if (fromCard.getBalance() < amount.doubleValue()) {
            throw new InsufficientBalanceException("Insufficient balance on source card");
        }

        // Perform transfer
        fromCard.setBalance(fromCard.getBalance() - amount.doubleValue());
        toCard.setBalance(toCard.getBalance() + amount.doubleValue());

        cardRepository.save(fromCard);
        cardRepository.save(toCard);

        // Create transaction record
        Transaction transaction = new Transaction();
        transaction.setFromCard(fromCard);
        transaction.setToCard(toCard);
        transaction.setAmount(amount);
        transaction.setTimestamp(Instant.now());
        transaction.setStatus("COMPLETED");

        return transactionRepository.save(transaction);
    }

    public List<Transaction> getUserTransactions(Long userId) {
        return transactionRepository.findByUserId(userId);
    }

    public List<Transaction> getCardTransactions(Long cardId, Long userId) {
        Card card = cardRepository.findByIdAndUserId(cardId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Card not found or does not belong to user"));
        return transactionRepository.findByCardId(cardId);
    }
}

