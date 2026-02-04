package com.atm;

import java.util.Scanner;

public class ConsoleAtmView implements AtmView {
    private final Scanner scanner;

    public ConsoleAtmView() {
        this.scanner = new Scanner(System.in);
    }

    @Override
    public void show(String message) {
        System.out.println(message);
    }

    @Override
    public String prompt(String message) {
        System.out.print(message);
        return scanner.nextLine();
    }

    @Override
    public void close() {
        scanner.close();
    }
}
