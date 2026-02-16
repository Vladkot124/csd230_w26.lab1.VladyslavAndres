package csd230.lab1.controllers;

public class MagazineNotFoundException extends RuntimeException {
    public MagazineNotFoundException(long id) {
        super("Magazine not found: " + id);
    }
}
