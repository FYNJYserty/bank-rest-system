package org.example.bankrestsystem.controller;

import org.example.bankrestsystem.config.CustomUserDetails;
import org.example.bankrestsystem.service.CardService;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.Collections;

@Controller
public class CardsController {

    private final CardService cardService;

    public CardsController(CardService cardService) {
        this.cardService = cardService;
    }

    @GetMapping("/cards")
    public String cards(Model model) {
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if (principal instanceof CustomUserDetails) {
            Long userId = ((CustomUserDetails) principal).getUser().getId();
            model.addAttribute("cards", cardService.getUserCardsList(userId));
        } else {
            model.addAttribute("cards", Collections.emptyList());
        }
        return "cards";
    }

}
