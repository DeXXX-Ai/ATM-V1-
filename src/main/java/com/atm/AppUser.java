package com.atm;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

/**
 * AppUser - Concrete implementation of User interface
 * Demonstrates Liskov Substitution Principle - can substitute User
 */
@Entity
public class AppUser implements User {
    // ORM/LSP: JPA entity that fulfills the User contract.
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private String role;
    private String pin;

    public AppUser() {}

    public AppUser(String name, String role, String pin) {
        this.name = name;
        this.role = role;
        this.pin = pin;
    }

    @Override
    public Long getId() { return id; }

    @Override
    public String getName() { return name; }

    @Override
    public String getRole() { return role; }

    @Override
    public String getPin() { return pin; }
}
