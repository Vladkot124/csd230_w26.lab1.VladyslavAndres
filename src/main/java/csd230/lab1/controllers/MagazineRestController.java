package csd230.lab1.controllers;

import csd230.lab1.entities.MagazineEntity;
import csd230.lab1.repositories.MagazineRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/rest/magazines")
@Tag(name = "Magazines REST", description = "CRUD operations for magazines")
public class MagazineRestController {

    private final MagazineRepository repo;

    public MagazineRestController(MagazineRepository repo) {
        this.repo = repo;
    }

    @Operation(summary = "Get all magazines")
    @ApiResponse(responseCode = "200", description = "Success")
    @GetMapping
    public ResponseEntity<List<MagazineEntity>> all() {
        return ResponseEntity.ok(repo.findAll());
    }

    @Operation(summary = "Get a magazine by id")
    @ApiResponse(responseCode = "200", description = "Found")
    @ApiResponse(responseCode = "404", description = "Not found")
    @GetMapping("/{id}")
    public ResponseEntity<MagazineEntity> one(@PathVariable long id) {
        MagazineEntity m = repo.findById(id).orElseThrow(() -> new MagazineNotFoundException(id));
        return ResponseEntity.ok(m);
    }

    @Operation(summary = "Create a new magazine")
    @ApiResponse(responseCode = "201", description = "Created")
    @PostMapping
    public ResponseEntity<MagazineEntity> create(@RequestBody MagazineEntity body) {
        MagazineEntity saved = repo.save(body);
        return ResponseEntity.status(201).body(saved);
    }

    @Operation(summary = "Replace a magazine by id")
    @ApiResponse(responseCode = "200", description = "Updated")
    @ApiResponse(responseCode = "404", description = "Not found")
    @PutMapping("/{id}")
    public ResponseEntity<MagazineEntity> replace(@PathVariable long id, @RequestBody MagazineEntity body) {
        MagazineEntity existing = repo.findById(id).orElseThrow(() -> new MagazineNotFoundException(id));

        // ProductEntity fields
        existing.setName(body.getName());
        existing.setDescription(body.getDescription());
        existing.setPrice(body.getPrice());

        // MagazineEntity fields
        existing.setIssueNumber(body.getIssueNumber());
        existing.setPublisher(body.getPublisher());

        return ResponseEntity.ok(repo.save(existing));
    }

    @Operation(summary = "Delete a magazine by id")
    @ApiResponse(responseCode = "204", description = "Deleted")
    @ApiResponse(responseCode = "404", description = "Not found")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable long id) {
        if (!repo.existsById(id)) throw new MagazineNotFoundException(id);
        repo.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
