package org.example.bankrestsystem.controller;

import org.example.bankrestsystem.config.CustomUserDetails;
import org.example.bankrestsystem.dto.TransferRequestDTO;
import org.example.bankrestsystem.entity.Transaction;
import org.example.bankrestsystem.service.TransactionService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
public class TransferController {
    
    private final TransactionService transactionService;

    public TransferController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @GetMapping("/transfer")
    public String transfer() {
        return "transfer";
    }

    @PostMapping("/api/transfer")
    @ResponseBody
    public ResponseEntity<?> transfer(@RequestBody TransferRequestDTO request) {
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if (!(principal instanceof CustomUserDetails)) {
            return ResponseEntity.status(401).body("Unauthorized");
        }
        
        Long userId = ((CustomUserDetails) principal).getUser().getId();
        
        try {
            Transaction transaction = transactionService.transferBetweenOwnCards(request, userId);
            return ResponseEntity.ok(transaction);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/api/user/transactions")
    @ResponseBody
    public ResponseEntity<?> getUserTransactions() {
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if (!(principal instanceof CustomUserDetails)) {
            return ResponseEntity.status(401).body("Unauthorized");
        }
        
        Long userId = ((CustomUserDetails) principal).getUser().getId();
        List<Transaction> transactions = transactionService.getUserTransactions(userId);
        return ResponseEntity.ok(transactions);
    }
}
