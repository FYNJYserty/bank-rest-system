package org.example.bankrestsystem.controller;

import org.example.bankrestsystem.entity.Card;
import org.example.bankrestsystem.entity.User;
import org.example.bankrestsystem.repository.CardRepository;
import org.example.bankrestsystem.repository.UserRepository;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.Optional;

@Controller
public class AdminController {

    private final UserRepository userRepository;
    private final CardRepository cardRepository;

    public AdminController(UserRepository userRepository, CardRepository cardRepository) {
        this.userRepository = userRepository;
        this.cardRepository = cardRepository;
    }

    @GetMapping("/admin/users")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public String listUsers(Model model) {
        model.addAttribute("users", userRepository.findAll());
        return "admin_users";
    }

    @PostMapping("/admin/users/delete/{id}")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public String deleteUser(@PathVariable Long id) {
        userRepository.deleteById(id);
        return "redirect:/admin/users";
    }

    @GetMapping("/admin/cards")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public String listCards(Model model) {
        model.addAttribute("cards", cardRepository.findAll());
        return "admin_cards";
    }

    @GetMapping("/admin/cards/edit/{id}")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public String editCardForm(@PathVariable Long id, Model model) {
        Optional<Card> card = cardRepository.findById(id);
        model.addAttribute("card", card.orElse(new Card()));
        return "admin_edit_card";
    }

    @PostMapping("/admin/cards/edit/{id}")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public String editCardSave(@PathVariable Long id,
                               @RequestParam String cardholderName,
                               @RequestParam String cardholderSurname,
                               @RequestParam String status,
                               @RequestParam Double balance) {
        Optional<Card> cardOpt = cardRepository.findById(id);
        if (cardOpt.isPresent()) {
            Card card = cardOpt.get();
            card.setCardholderName(cardholderName);
            card.setCardholderSurname(cardholderSurname);
            card.setStatus(status);
            card.setBalance(balance);
            cardRepository.save(card);
        }
        return "redirect:/admin/cards";
    }

    @GetMapping("/admin/create")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public String createForm(Model model) {
        model.addAttribute("card", new Card());
        return "create_card";
    }

    @PostMapping("/admin/create")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public String createCard(@RequestParam Long userId,
                             @RequestParam String cardholderName,
                             @RequestParam String cardholderSurname,
                             @RequestParam String status,
                             @RequestParam Double balance) {
        Card card = new Card();
        card.setUserId(userId);
        card.setCardholderName(cardholderName);
        card.setCardholderSurname(cardholderSurname);
        card.setStatus(status);
        card.setBalance(balance);
        card.setCardNumber("encrypted_generated");
        card.setExpiryDate(new Date());
        cardRepository.save(card);
        return "redirect:/cards";
    }
}
