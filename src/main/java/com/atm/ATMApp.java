package com.atm;

public class ATMApp {
    public static void main(String[] args) {
        ATMService service = new ATMService();
        AtmView view = new ConsoleAtmView();
        AtmController controller = new AtmController(service, view);
        controller.run();
    }
}
