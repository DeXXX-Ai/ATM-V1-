package com.atm;

/**
 * User interface - demonstrates Liskov Substitution Principle
 * Any class implementing this interface can be substituted for User
 */
public interface User {
    // ISP/LSP: small contract implemented by user entities.
    Long getId();
    String getName();
    String getRole();
    String getPin();
}
