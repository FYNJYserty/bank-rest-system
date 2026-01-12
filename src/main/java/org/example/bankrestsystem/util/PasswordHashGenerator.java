package org.example.bankrestsystem.util;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

/**
 * Утилита для генерации BCrypt хешей паролей
 * Используйте этот класс для создания правильных хешей для тестовых пользователей
 */
public class PasswordHashGenerator {
    public static void main(String[] args) {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder(12);
        
        // Генерируем хеши для тестовых паролей
        System.out.println("=== BCrypt Password Hashes ===");
        System.out.println("admin123: " + encoder.encode("admin123"));
        System.out.println("user123: " + encoder.encode("user123"));
        System.out.println("maria123: " + encoder.encode("maria123"));
        System.out.println("password: " + encoder.encode("password"));
    }
}

