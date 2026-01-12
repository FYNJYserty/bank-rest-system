package org.example.bankrestsystem.entity;

public enum CardStatus {
    ACTIVE("Активна"),
    BLOCKED("Заблокирована"),
    EXPIRED("Истек срок");
    
    private final String displayName;
    
    CardStatus(String displayName) {
        this.displayName = displayName;
    }
    
    public String getDisplayName() {
        return displayName;
    }
    
    public static CardStatus fromString(String status) {
        if (status == null) {
            return null;
        }
        for (CardStatus cardStatus : CardStatus.values()) {
            if (cardStatus.name().equalsIgnoreCase(status) || 
                cardStatus.displayName.equalsIgnoreCase(status)) {
                return cardStatus;
            }
        }
        return null;
    }
}

