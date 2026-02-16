package csd230.lab1.controllers;

import csd230.lab1.entities.TicketEntity;
import csd230.lab1.repositories.TicketRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/rest/tickets")
@Tag(name = "Tickets REST", description = "CRUD operations for tickets")
public class TicketRestController {

    private final TicketRepository repo;

    public TicketRestController(TicketRepository repo) {
        this.repo = repo;
    }

    @Operation(summary = "Get all tickets")
    @ApiResponse(responseCode = "200", description = "Success")
    @GetMapping
    public ResponseEntity<List<TicketEntity>> all() {
        return ResponseEntity.ok(repo.findAll());
    }

    @Operation(summary = "Get a ticket by id")
    @ApiResponse(responseCode = "200", description = "Found")
    @ApiResponse(responseCode = "404", description = "Not found")
    @GetMapping("/{id}")
    public ResponseEntity<TicketEntity> one(@PathVariable long id) {
        TicketEntity t = repo.findById(id).orElseThrow(() -> new TicketNotFoundException(id));
        return ResponseEntity.ok(t);
    }

    @Operation(summary = "Create a new ticket")
    @ApiResponse(responseCode = "201", description = "Created")
    @PostMapping
    public ResponseEntity<TicketEntity> create(@RequestBody TicketEntity body) {
        TicketEntity saved = repo.save(body);
        return ResponseEntity.status(201).body(saved);
    }

    @Operation(summary = "Replace a ticket by id")
    @ApiResponse(responseCode = "200", description = "Updated")
    @ApiResponse(responseCode = "404", description = "Not found")
    @PutMapping("/{id}")
    public ResponseEntity<TicketEntity> replace(@PathVariable long id, @RequestBody TicketEntity body) {
        TicketEntity existing = repo.findById(id).orElseThrow(() -> new TicketNotFoundException(id));

        // ProductEntity fields
        existing.setName(body.getName());
        existing.setDescription(body.getDescription());
        existing.setPrice(body.getPrice());

        // TicketEntity fields
        existing.setEventName(body.getEventName());
        existing.setEventDate(body.getEventDate());

        return ResponseEntity.ok(repo.save(existing));
    }

    @Operation(summary = "Delete a ticket by id")
    @ApiResponse(responseCode = "204", description = "Deleted")
    @ApiResponse(responseCode = "404", description = "Not found")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable long id) {
        if (!repo.existsById(id)) throw new TicketNotFoundException(id);
        repo.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
