package csd230.lab1.controllers;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

@RestControllerAdvice
public class ApiExceptionHandler {

    @ExceptionHandler({
            BookNotFoundException.class,
            MagazineNotFoundException.class,
            DiscMagNotFoundException.class,
            TicketNotFoundException.class
    })
    public ResponseEntity<Map<String, Object>> handleNotFound(RuntimeException ex) {
        return ResponseEntity.status(404).body(Map.of(
                "status", 404,
                "message", ex.getMessage()
        ));
    }
}
