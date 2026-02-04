package com.atm;

public interface AtmView {
    // MVC (View): UI contract for input/output.
    void show(String message);
    String prompt(String message);
    void close();
}
