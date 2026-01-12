package org.example.bankrestsystem.util;

public class CardMaskingUtil {
    
    public static String maskCardNumber(String cardNumber) {
        if (cardNumber == null || cardNumber.length() < 4) {
            return "****";
        }
        
        // Формат: *** *** *** 1234
        String lastFour = cardNumber.substring(cardNumber.length() - 4);
        return "*** *** *** " + lastFour;
    }
    
    public static String maskCardNumberFromEncrypted(String encryptedCardNumber) {
        if (encryptedCardNumber == null || encryptedCardNumber.isEmpty()) {
            return "****";
        }
        
        try {
            String decrypted = CardEncryptionUtil.decrypt(encryptedCardNumber);
            return maskCardNumber(decrypted);
        } catch (Exception e) {
            return "****";
        }
    }
}

