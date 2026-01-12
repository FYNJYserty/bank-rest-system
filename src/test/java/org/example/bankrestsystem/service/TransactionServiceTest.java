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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Calendar;
import java.util.Date;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TransactionServiceTest {

    @Mock
    private TransactionRepository transactionRepository;

    @Mock
    private CardRepository cardRepository;

    @InjectMocks
    private TransactionService transactionService;

    private TransferRequestDTO transferRequest;
    private Card fromCard;
    private Card toCard;

    @BeforeEach
    void setUp() {
        transferRequest = new TransferRequestDTO();
        transferRequest.setFromCardId(1L);
        transferRequest.setToCardId(2L);
        transferRequest.setAmount(new BigDecimal("100.00"));

        fromCard = new Card();
        fromCard.setId(1L);
        fromCard.setUserId(1L);
        fromCard.setBalance(1000.0);
        fromCard.setStatus(CardStatus.ACTIVE.name());
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.YEAR, 3);
        fromCard.setExpiryDate(cal.getTime());

        toCard = new Card();
        toCard.setId(2L);
        toCard.setUserId(1L);
        toCard.setBalance(500.0);
        toCard.setStatus(CardStatus.ACTIVE.name());
        toCard.setExpiryDate(cal.getTime());
    }

    @Test
    void testTransfer_Success() {
        when(cardRepository.findByIdAndUserId(1L, 1L)).thenReturn(Optional.of(fromCard));
        when(cardRepository.findByIdAndUserId(2L, 1L)).thenReturn(Optional.of(toCard));
        when(cardRepository.save(any(Card.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(transactionRepository.save(any(Transaction.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Transaction result = transactionService.transferBetweenOwnCards(transferRequest, 1L);

        assertNotNull(result);
        assertEquals(900.0, fromCard.getBalance(), 0.01);
        assertEquals(600.0, toCard.getBalance(), 0.01);
        verify(cardRepository, times(2)).save(any(Card.class));
        verify(transactionRepository, times(1)).save(any(Transaction.class));
    }

    @Test
    void testTransfer_InsufficientBalance() {
        fromCard.setBalance(50.0);
        when(cardRepository.findByIdAndUserId(1L, 1L)).thenReturn(Optional.of(fromCard));
        when(cardRepository.findByIdAndUserId(2L, 1L)).thenReturn(Optional.of(toCard));

        assertThrows(InsufficientBalanceException.class, () -> {
            transactionService.transferBetweenOwnCards(transferRequest, 1L);
        });

        verify(cardRepository, never()).save(any(Card.class));
        verify(transactionRepository, never()).save(any(Transaction.class));
    }

    @Test
    void testTransfer_FromCardNotFound() {
        when(cardRepository.findByIdAndUserId(1L, 1L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> {
            transactionService.transferBetweenOwnCards(transferRequest, 1L);
        });
    }

    @Test
    void testTransfer_ToCardNotFound() {
        when(cardRepository.findByIdAndUserId(1L, 1L)).thenReturn(Optional.of(fromCard));
        when(cardRepository.findByIdAndUserId(2L, 1L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> {
            transactionService.transferBetweenOwnCards(transferRequest, 1L);
        });
    }

    @Test
    void testTransfer_BlockedCard() {
        fromCard.setStatus(CardStatus.BLOCKED.name());
        when(cardRepository.findByIdAndUserId(1L, 1L)).thenReturn(Optional.of(fromCard));
        when(cardRepository.findByIdAndUserId(2L, 1L)).thenReturn(Optional.of(toCard));

        assertThrows(InvalidCardStatusException.class, () -> {
            transactionService.transferBetweenOwnCards(transferRequest, 1L);
        });
    }

    @Test
    void testTransfer_SameCard() {
        transferRequest.setToCardId(1L);
        when(cardRepository.findByIdAndUserId(1L, 1L)).thenReturn(Optional.of(fromCard));

        assertThrows(IllegalArgumentException.class, () -> {
            transactionService.transferBetweenOwnCards(transferRequest, 1L);
        });
    }
}

