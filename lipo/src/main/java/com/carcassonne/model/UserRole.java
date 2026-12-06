package com.carcassonne.model;

public enum UserRole {
    JOUEUR("Joueur", "Participez aux parties de Carcassonne"),
    SPECTATEUR("Spectateur", "Observez les parties en cours"),
    ARBITRE("Arbitre", "Gerez et supervisez les parties");
    
    private final String displayName;
    private final String description;
    
    UserRole(String displayName, String description) {
        this.displayName = displayName;
        this.description = description;
    }
    
    public String getDisplayName() {
        return displayName;
    }
    
    public String getDescription() {
        return description;
    }
}
