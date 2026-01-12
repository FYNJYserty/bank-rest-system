package org.example.bankrestsystem.controller;

import org.example.bankrestsystem.entity.User;
import org.example.bankrestsystem.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class RegistController {
    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @GetMapping("/regist")
    public String regist(Model model) {
        model.addAttribute("user", new User());
        return "regist";
    }

    @PostMapping("/regist")
    public String regist(User user) {
        if (userRepository.findByUsername(user.getUsername()).isPresent()) {
            return "redirect:/regist";
        }

        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setRole("USER");
        userRepository.save(user);
        return "login";
    }
}
