package org.example.bankrestsystem.service;

import org.example.bankrestsystem.entity.User;
import org.example.bankrestsystem.repository.UserRepository;
import org.example.bankrestsystem.config.CustomUserDetails;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    @Autowired
    private UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String login) throws UsernameNotFoundException {
        Optional<User> myUser = userRepository.findByUsername(login);
        return myUser.map(CustomUserDetails::new)
            .orElseThrow(() -> new UsernameNotFoundException(login + " not found"));
    }
}
