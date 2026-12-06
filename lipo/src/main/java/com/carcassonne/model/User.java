package com.carcassonne.model;

public class User {
    private int id;
    private String pseudo;
    private UserRole role;
    
    public User(int id, String pseudo, UserRole role) {
        this.id = id;
        this.pseudo = pseudo;
        this.role = role;
    }
    
    public int getId() {
        return id;
    }
    
    public String getPseudo() {
        return pseudo;
    }
    
    public UserRole getRole() {
        return role;
    }
    
    @Override
    public String toString() {
        return "User{id=" + id + ", pseudo='" + pseudo + "', role=" + role + "}";
    }
}
