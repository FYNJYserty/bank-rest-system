package org.example.bankrestsystem.controller.api;

import org.example.bankrestsystem.config.CustomUserDetails;
import org.example.bankrestsystem.dto.CardRequestDTO;
import org.example.bankrestsystem.dto.CardResponseDTO;
import org.example.bankrestsystem.service.CardService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/cards")
public class CardRestController {

    private final CardService cardService;

    public CardRestController(CardService cardService) {
        this.cardService = cardService;
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<CardResponseDTO> createCard(@Valid @RequestBody CardRequestDTO request) {
        CardResponseDTO card = cardService.createCard(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(card);
    }

    @GetMapping("/{id}")
    public ResponseEntity<CardResponseDTO> getCardById(
            @PathVariable Long id,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        boolean isAdmin = userDetails.getAuthorities().stream()
                .anyMatch(auth -> auth.getAuthority().equals("ROLE_ADMIN"));
        Long userId = isAdmin ? null : getUserId(userDetails);
        CardResponseDTO card = cardService.getCardById(id, userId, isAdmin);
        return ResponseEntity.ok(card);
    }

    @GetMapping
    public ResponseEntity<Page<CardResponseDTO>> getCards(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "ASC") String sortDir,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        
        boolean isAdmin = userDetails.getAuthorities().stream()
                .anyMatch(auth -> auth.getAuthority().equals("ROLE_ADMIN"));
        
        Sort sort = sortDir.equalsIgnoreCase("DESC") ? 
                Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);
        
        Page<CardResponseDTO> cards;
        if (isAdmin) {
            cards = cardService.getAllCards(status, search, pageable);
        } else {
            Long userId = getUserId(userDetails);
            cards = cardService.getUserCards(userId, status, search, pageable);
        }
        
        return ResponseEntity.ok(cards);
    }

    @PutMapping("/{id}")
    public ResponseEntity<CardResponseDTO> updateCard(
            @PathVariable Long id,
            @Valid @RequestBody CardRequestDTO request,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        boolean isAdmin = userDetails.getAuthorities().stream()
                .anyMatch(auth -> auth.getAuthority().equals("ROLE_ADMIN"));
        Long userId = isAdmin ? null : getUserId(userDetails);
        CardResponseDTO card = cardService.updateCard(id, request, userId, isAdmin);
        return ResponseEntity.ok(card);
    }

    @PostMapping("/{id}/block")
    public ResponseEntity<CardResponseDTO> blockCard(
            @PathVariable Long id,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        boolean isAdmin = userDetails.getAuthorities().stream()
                .anyMatch(auth -> auth.getAuthority().equals("ROLE_ADMIN"));
        Long userId = isAdmin ? null : getUserId(userDetails);
        CardResponseDTO card = cardService.blockCard(id, userId, isAdmin);
        return ResponseEntity.ok(card);
    }

    @PostMapping("/{id}/activate")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<CardResponseDTO> activateCard(@PathVariable Long id) {
        CardResponseDTO card = cardService.activateCard(id);
        return ResponseEntity.ok(card);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteCard(@PathVariable Long id) {
        cardService.deleteCard(id);
        return ResponseEntity.noContent().build();
    }

    private Long getUserId(CustomUserDetails userDetails) {
        return userDetails.getUser().getId();
    }
}

