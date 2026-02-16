package csd230.lab1.controllers;

import csd230.lab1.entities.BookEntity;
import csd230.lab1.repositories.BookEntityRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/rest/books")
@Tag(name = "Books REST", description = "CRUD operations for books")
public class BookRestController {

    private final BookEntityRepository repo;

    public BookRestController(BookEntityRepository repo) {
        this.repo = repo;
    }

    @Operation(summary = "Get all books")
    @ApiResponse(responseCode = "200", description = "Success")
    @GetMapping
    public ResponseEntity<List<BookEntity>> all() {
        return ResponseEntity.ok(repo.findAll());
    }
    @GetMapping("/search")
    public ResponseEntity<List<BookEntity>> search(
            @RequestParam(required = false) String author,
            @RequestParam(required = false) String isbn
    ) {
        if (author != null && !author.isBlank()) {
            return ResponseEntity.ok(repo.findByAuthorContainingIgnoreCase(author));
        }
        if (isbn != null && !isbn.isBlank()) {
            return ResponseEntity.ok(repo.findByIsbnContainingIgnoreCase(isbn));
        }
        return ResponseEntity.ok(repo.findAll());
    }

    @Operation(summary = "Get a book by id")
    @ApiResponse(responseCode = "200", description = "Found")
    @ApiResponse(responseCode = "404", description = "Not found")
    @GetMapping("/{id}")
    public ResponseEntity<BookEntity> one(@PathVariable long id) {
        BookEntity book = repo.findById(id).orElseThrow(() -> new BookNotFoundException(id));
        return ResponseEntity.ok(book);
    }

    @Operation(summary = "Create a new book")
    @ApiResponse(responseCode = "201", description = "Created")
    @PostMapping
    public ResponseEntity<BookEntity> create(@RequestBody BookEntity body) {
        BookEntity b = new BookEntity(
                body.getName(),
                body.getDescription(),
                body.getPrice(),
                body.getIsbn(),
                body.getAuthor(),
                body.getCopies()
        );

        BookEntity saved = repo.save(b);
        return ResponseEntity.status(201).body(saved);
    }

    @Operation(summary = "Replace a book by id")
    @ApiResponse(responseCode = "200", description = "Updated")
    @ApiResponse(responseCode = "404", description = "Not found")
    @PutMapping("/{id}")
    public ResponseEntity<BookEntity> replace(@PathVariable long id, @RequestBody BookEntity body) {
        BookEntity existing = repo.findById(id).orElseThrow(() -> new BookNotFoundException(id));

        // fields from ProductEntity (inherited)
        existing.setName(body.getName());
        existing.setDescription(body.getDescription());
        existing.setPrice(body.getPrice());

        // fields from BookEntity
        existing.setIsbn(body.getIsbn());
        existing.setAuthor(body.getAuthor());
        existing.setCopies(body.getCopies());

        return ResponseEntity.ok(repo.save(existing));
    }


    @Operation(summary = "Delete a book by id")
    @ApiResponse(responseCode = "204", description = "Deleted")
    @ApiResponse(responseCode = "404", description = "Not found")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable long id) {
        if (!repo.existsById(id)) throw new BookNotFoundException(id);
        repo.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
