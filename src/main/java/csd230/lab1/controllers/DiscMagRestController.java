package csd230.lab1.controllers;

import csd230.lab1.entities.DiscMagEntity;
import csd230.lab1.repositories.DiscMagRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/rest/discmags")
@Tag(name = "DiscMags REST", description = "CRUD operations for disc magazines")
public class DiscMagRestController {

    private final DiscMagRepository repo;

    public DiscMagRestController(DiscMagRepository repo) {
        this.repo = repo;
    }

    @Operation(summary = "Get all disc magazines")
    @ApiResponse(responseCode = "200", description = "Success")
    @GetMapping
    public ResponseEntity<List<DiscMagEntity>> all() {
        return ResponseEntity.ok(repo.findAll());
    }

    @Operation(summary = "Get a disc magazine by id")
    @ApiResponse(responseCode = "200", description = "Found")
    @ApiResponse(responseCode = "404", description = "Not found")
    @GetMapping("/{id}")
    public ResponseEntity<DiscMagEntity> one(@PathVariable long id) {
        DiscMagEntity d = repo.findById(id).orElseThrow(() -> new DiscMagNotFoundException(id));
        return ResponseEntity.ok(d);
    }

    @Operation(summary = "Create a new disc magazine")
    @ApiResponse(responseCode = "201", description = "Created")
    @PostMapping
    public ResponseEntity<DiscMagEntity> create(@RequestBody DiscMagEntity body) {
        DiscMagEntity saved = repo.save(body);
        return ResponseEntity.status(201).body(saved);
    }

    @Operation(summary = "Replace a disc magazine by id")
    @ApiResponse(responseCode = "200", description = "Updated")
    @ApiResponse(responseCode = "404", description = "Not found")
    @PutMapping("/{id}")
    public ResponseEntity<DiscMagEntity> replace(@PathVariable long id, @RequestBody DiscMagEntity body) {
        DiscMagEntity existing = repo.findById(id).orElseThrow(() -> new DiscMagNotFoundException(id));

        // ProductEntity fields (through MagazineEntity -> ProductEntity)
        existing.setName(body.getName());
        existing.setDescription(body.getDescription());
        existing.setPrice(body.getPrice());

        // MagazineEntity fields (DiscMag extends Magazine)
        existing.setIssueNumber(body.getIssueNumber());
        existing.setPublisher(body.getPublisher());

        // DiscMagEntity field
        existing.setDiscType(body.getDiscType());

        return ResponseEntity.ok(repo.save(existing));
    }

    @Operation(summary = "Delete a disc magazine by id")
    @ApiResponse(responseCode = "204", description = "Deleted")
    @ApiResponse(responseCode = "404", description = "Not found")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable long id) {
        if (!repo.existsById(id)) throw new DiscMagNotFoundException(id);
        repo.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
