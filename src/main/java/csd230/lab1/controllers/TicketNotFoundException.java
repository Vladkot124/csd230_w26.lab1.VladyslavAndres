package csd230.lab1.controllers;

public class TicketNotFoundException extends RuntimeException {
    public TicketNotFoundException(long id) {
        super("Ticket not found: " + id);
    }
}
