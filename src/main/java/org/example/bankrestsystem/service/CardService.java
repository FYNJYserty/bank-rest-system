package org.example.bankrestsystem.service;

import org.example.bankrestsystem.dto.CardRequestDTO;
import org.example.bankrestsystem.dto.CardResponseDTO;
import org.example.bankrestsystem.entity.Card;
import org.example.bankrestsystem.entity.CardStatus;
import org.example.bankrestsystem.exception.InvalidCardStatusException;
import org.example.bankrestsystem.exception.ResourceNotFoundException;
import org.example.bankrestsystem.repository.CardRepository;
import org.example.bankrestsystem.repository.UserRepository;
import org.example.bankrestsystem.util.CardEncryptionUtil;
import org.example.bankrestsystem.util.CardMaskingUtil;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class CardService {

    private final CardRepository cardRepository;
    private final UserRepository userRepository;

    public CardService(CardRepository cardRepository, UserRepository userRepository) {
        this.cardRepository = cardRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public CardResponseDTO createCard(CardRequestDTO request) {
        if (!userRepository.existsById(request.getUserId())) {
            throw new ResourceNotFoundException("User not found with id: " + request.getUserId());
        }

        Card card = new Card();
        card.setUserId(request.getUserId());
        card.setCardholderName(request.getCardholderName());
        card.setCardholderSurname(request.getCardholderSurname());
        
        // Generate card number and encrypt it
        String cardNumber = CardEncryptionUtil.generateCardNumber();
        card.setCardNumber(CardEncryptionUtil.encrypt(cardNumber));
        
        // Set expiry date (default 3 years from now)
        if (request.getExpiryDate() != null) {
            card.setExpiryDate(request.getExpiryDate());
        } else {
            Calendar cal = Calendar.getInstance();
            cal.add(Calendar.YEAR, 3);
            card.setExpiryDate(cal.getTime());
        }
        
        // Set status
        if (request.getStatus() != null) {
            CardStatus status = CardStatus.fromString(request.getStatus());
            if (status == null) {
                throw new InvalidCardStatusException("Invalid status: " + request.getStatus());
            }
            card.setStatus(status.name());
        } else {
            card.setStatus(CardStatus.ACTIVE.name());
        }
        
        // Set balance
        card.setBalance(request.getBalance() != null ? request.getBalance() : 0.0);
        
        // Check if card is expired
        updateCardExpiryStatus(card);
        
        Card savedCard = cardRepository.save(card);
        return convertToDTO(savedCard);
    }

    @Transactional(readOnly = true)
    public CardResponseDTO getCardById(Long id, Long userId, boolean isAdmin) {
        Card card;
        if (isAdmin) {
            card = cardRepository.findById(id)
                    .orElseThrow(() -> new ResourceNotFoundException("Card not found with id: " + id));
        } else {
            card = cardRepository.findByIdAndUserId(id, userId)
                    .orElseThrow(() -> new ResourceNotFoundException("Card not found with id: " + id));
        }
        return convertToDTO(card);
    }

    @Transactional(readOnly = true)
    public Page<CardResponseDTO> getUserCards(Long userId, String status, String search, Pageable pageable) {
        Page<Card> cards;
        
        if (status != null && !status.isEmpty() && search != null && !search.isEmpty()) {
            cards = cardRepository.findByUserIdAndStatusAndSearch(userId, status, search, pageable);
        } else if (status != null && !status.isEmpty()) {
            cards = cardRepository.findByUserIdAndStatus(userId, status, pageable);
        } else if (search != null && !search.isEmpty()) {
            cards = cardRepository.findByUserIdAndSearch(userId, search, pageable);
        } else {
            cards = cardRepository.findByUserId(userId, pageable);
        }
        
        return cards.map(this::convertToDTO);
    }

    @Transactional(readOnly = true)
    public Page<CardResponseDTO> getAllCards(String status, String search, Pageable pageable) {
        Page<Card> cards = cardRepository.findAllWithFilters(status, search, pageable);
        return cards.map(this::convertToDTO);
    }

    @Transactional
    public CardResponseDTO updateCard(Long id, CardRequestDTO request, Long userId, boolean isAdmin) {
        Card card;
        if (isAdmin) {
            card = cardRepository.findById(id)
                    .orElseThrow(() -> new ResourceNotFoundException("Card not found with id: " + id));
        } else {
            card = cardRepository.findByIdAndUserId(id, userId)
                    .orElseThrow(() -> new ResourceNotFoundException("Card not found with id: " + id));
        }

        if (request.getCardholderName() != null) {
            card.setCardholderName(request.getCardholderName());
        }
        if (request.getCardholderSurname() != null) {
            card.setCardholderSurname(request.getCardholderSurname());
        }
        if (request.getStatus() != null) {
            CardStatus status = CardStatus.fromString(request.getStatus());
            if (status == null) {
                throw new InvalidCardStatusException("Invalid status: " + request.getStatus());
            }
            card.setStatus(status.name());
        }
        if (request.getBalance() != null) {
            card.setBalance(request.getBalance());
        }
        if (request.getExpiryDate() != null) {
            card.setExpiryDate(request.getExpiryDate());
        }

        updateCardExpiryStatus(card);
        Card savedCard = cardRepository.save(card);
        return convertToDTO(savedCard);
    }

    @Transactional
    public CardResponseDTO blockCard(Long id, Long userId, boolean isAdmin) {
        Card card;
        if (isAdmin) {
            card = cardRepository.findById(id)
                    .orElseThrow(() -> new ResourceNotFoundException("Card not found with id: " + id));
        } else {
            card = cardRepository.findByIdAndUserId(id, userId)
                    .orElseThrow(() -> new ResourceNotFoundException("Card not found with id: " + id));
        }

        if (CardStatus.EXPIRED.name().equals(card.getStatus())) {
            throw new InvalidCardStatusException("Cannot block expired card");
        }
        
        card.setStatus(CardStatus.BLOCKED.name());
        Card savedCard = cardRepository.save(card);
        return convertToDTO(savedCard);
    }

    @Transactional
    public CardResponseDTO activateCard(Long id) {
        Card card = cardRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Card not found with id: " + id));

        if (CardStatus.EXPIRED.name().equals(card.getStatus())) {
            throw new InvalidCardStatusException("Cannot activate expired card");
        }

        card.setStatus(CardStatus.ACTIVE.name());
        Card savedCard = cardRepository.save(card);
        return convertToDTO(savedCard);
    }

    @Transactional
    public void deleteCard(Long id) {
        if (!cardRepository.existsById(id)) {
            throw new ResourceNotFoundException("Card not found with id: " + id);
        }
        cardRepository.deleteById(id);
    }

    @Transactional
    public void updateCardExpiryStatus(Card card) {
        if (card.getExpiryDate() != null && card.getExpiryDate().before(new Date())) {
            if (!CardStatus.EXPIRED.name().equals(card.getStatus())) {
                card.setStatus(CardStatus.EXPIRED.name());
            }
        }
    }

    @Transactional
    public void updateAllCardsExpiryStatus() {
        List<Card> cards = cardRepository.findAll();
        Date now = new Date();
        for (Card card : cards) {
            if (card.getExpiryDate() != null && card.getExpiryDate().before(now)) {
                if (!CardStatus.EXPIRED.name().equals(card.getStatus())) {
                    card.setStatus(CardStatus.EXPIRED.name());
                    cardRepository.save(card);
                }
            }
        }
    }

    private CardResponseDTO convertToDTO(Card card) {
        CardResponseDTO dto = new CardResponseDTO();
        dto.setId(card.getId());
        dto.setUserId(card.getUserId());
        dto.setCardNumber(CardMaskingUtil.maskCardNumberFromEncrypted(card.getCardNumber()));
        dto.setExpiryDate(card.getExpiryDate());
        dto.setStatus(card.getStatus());
        dto.setBalance(card.getBalance());
        dto.setCardholderName(card.getCardholderName());
        dto.setCardholderSurname(card.getCardholderSurname());
        return dto;
    }

    public Card getCardEntityById(Long id) {
        return cardRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Card not found with id: " + id));
    }

    @Transactional(readOnly = true)
    public List<CardResponseDTO> getUserCardsList(Long userId) {
        List<Card> cards = cardRepository.findByUserId(userId);
        return cards.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
}

