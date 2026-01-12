package org.example.bankrestsystem.controller;

import org.example.bankrestsystem.config.CustomUserDetails;
import org.example.bankrestsystem.service.CardService;
import org.example.bankrestsystem.service.TransactionService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.HashMap;
import java.util.Map;

@Controller
public class MainController {
    
    private final CardService cardService;
    private final TransactionService transactionService;

    public MainController(CardService cardService, TransactionService transactionService) {
        this.cardService = cardService;
        this.transactionService = transactionService;
    }

    @GetMapping("/")
    public String index() {
        return "main";
    }

    @GetMapping("/transactions")
    public String transactions(Model model) {
        return "transactions";
    }

    @GetMapping("/api/user/profile")
    @ResponseBody
    public ResponseEntity<?> getUserProfile() {
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if (!(principal instanceof CustomUserDetails)) {
            return ResponseEntity.status(401).body("Unauthorized");
        }
        
        CustomUserDetails userDetails = (CustomUserDetails) principal;
        Long userId = userDetails.getUser().getId();
        
        Map<String, Object> profile = new HashMap<>();
        profile.put("username", userDetails.getUsername());
        profile.put("userId", userId);
        profile.put("cardsCount", cardService.getUserCardsList(userId).size());
        profile.put("totalBalance", cardService.getUserCardsList(userId).stream()
                .mapToDouble(card -> card.getBalance())
                .sum());
        profile.put("transactionsCount", transactionService.getUserTransactions(userId).size());
        
        return ResponseEntity.ok(profile);
    }
}

