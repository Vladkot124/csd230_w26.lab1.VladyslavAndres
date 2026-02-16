package csd230.lab1.controllers;

public class DiscMagNotFoundException extends RuntimeException {
    public DiscMagNotFoundException(long id) {
        super("DiscMag not found: " + id);
    }
}
