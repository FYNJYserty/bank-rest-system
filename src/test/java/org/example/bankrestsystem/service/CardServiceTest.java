package org.example.bankrestsystem.service;

import org.example.bankrestsystem.dto.CardRequestDTO;
import org.example.bankrestsystem.entity.Card;
import org.example.bankrestsystem.entity.CardStatus;
import org.example.bankrestsystem.exception.InvalidCardStatusException;
import org.example.bankrestsystem.exception.ResourceNotFoundException;
import org.example.bankrestsystem.repository.CardRepository;
import org.example.bankrestsystem.repository.UserRepository;
import org.example.bankrestsystem.util.CardEncryptionUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Calendar;
import java.util.Date;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CardServiceTest {

    @Mock
    private CardRepository cardRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private CardService cardService;

    private CardRequestDTO cardRequestDTO;
    private Card card;

    @BeforeEach
    void setUp() {
        cardRequestDTO = new CardRequestDTO();
        cardRequestDTO.setUserId(1L);
        cardRequestDTO.setCardholderName("Иван");
        cardRequestDTO.setCardholderSurname("Иванов");
        cardRequestDTO.setBalance(1000.0);
        cardRequestDTO.setStatus("ACTIVE");

        card = new Card();
        card.setId(1L);
        card.setUserId(1L);
        card.setCardholderName("Иван");
        card.setCardholderSurname("Иванов");
        card.setBalance(1000.0);
        card.setStatus(CardStatus.ACTIVE.name());
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.YEAR, 3);
        card.setExpiryDate(cal.getTime());
        card.setCardNumber(CardEncryptionUtil.encrypt("1234567890123456"));
    }

    @Test
    void testCreateCard_Success() {
        when(userRepository.existsById(1L)).thenReturn(true);
        when(cardRepository.save(any(Card.class))).thenReturn(card);

        var result = cardService.createCard(cardRequestDTO);

        assertNotNull(result);
        assertEquals(card.getId(), result.getId());
        assertEquals(card.getUserId(), result.getUserId());
        verify(cardRepository, times(1)).save(any(Card.class));
    }

    @Test
    void testCreateCard_UserNotFound() {
        when(userRepository.existsById(1L)).thenReturn(false);

        assertThrows(ResourceNotFoundException.class, () -> {
            cardService.createCard(cardRequestDTO);
        });

        verify(cardRepository, never()).save(any(Card.class));
    }

    @Test
    void testCreateCard_InvalidStatus() {
        cardRequestDTO.setStatus("INVALID_STATUS");
        when(userRepository.existsById(1L)).thenReturn(true);

        assertThrows(InvalidCardStatusException.class, () -> {
            cardService.createCard(cardRequestDTO);
        });
    }

    @Test
    void testBlockCard_Success() {
        when(cardRepository.findByIdAndUserId(1L, 1L)).thenReturn(Optional.of(card));
        when(cardRepository.save(any(Card.class))).thenReturn(card);

        var result = cardService.blockCard(1L, 1L, false);

        assertNotNull(result);
        assertEquals(CardStatus.BLOCKED.name(), card.getStatus());
        verify(cardRepository, times(1)).save(card);
    }

    @Test
    void testBlockCard_NotFound() {
        when(cardRepository.findByIdAndUserId(1L, 1L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> {
            cardService.blockCard(1L, 1L, false);
        });
    }

    @Test
    void testBlockCard_ExpiredCard() {
        card.setStatus(CardStatus.EXPIRED.name());
        when(cardRepository.findByIdAndUserId(1L, 1L)).thenReturn(Optional.of(card));

        assertThrows(InvalidCardStatusException.class, () -> {
            cardService.blockCard(1L, 1L, false);
        });
    }

    @Test
    void testActivateCard_Success() {
        card.setStatus(CardStatus.BLOCKED.name());
        when(cardRepository.findById(1L)).thenReturn(Optional.of(card));
        when(cardRepository.save(any(Card.class))).thenReturn(card);

        var result = cardService.activateCard(1L);

        assertNotNull(result);
        assertEquals(CardStatus.ACTIVE.name(), card.getStatus());
        verify(cardRepository, times(1)).save(card);
    }

    @Test
    void testDeleteCard_Success() {
        when(cardRepository.existsById(1L)).thenReturn(true);
        doNothing().when(cardRepository).deleteById(1L);

        cardService.deleteCard(1L);

        verify(cardRepository, times(1)).deleteById(1L);
    }

    @Test
    void testDeleteCard_NotFound() {
        when(cardRepository.existsById(1L)).thenReturn(false);

        assertThrows(ResourceNotFoundException.class, () -> {
            cardService.deleteCard(1L);
        });

        verify(cardRepository, never()).deleteById(any());
    }
}

