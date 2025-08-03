package com.perpustakaan.librarybackend.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.perpustakaan.librarybackend.dto.BookRequest;
import com.perpustakaan.librarybackend.dto.MessageResponse;
import com.perpustakaan.librarybackend.dto.RackRequest;
import com.perpustakaan.librarybackend.model.Book;
import com.perpustakaan.librarybackend.model.Rack;
import com.perpustakaan.librarybackend.service.CatalogService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/catalog")
public class CatalogController {

    @Autowired
    private CatalogService catalogService;

    @Autowired
    private ObjectMapper objectMapper;

    // --- Rack Endpoints ---
    @GetMapping("/racks")
    public List<Rack> getAllRacks() {
        return catalogService.getAllRacks();
    }

    @GetMapping("/racks/{id}")
    public Rack getRackById(@PathVariable Long id) {
        return catalogService.getRackById(id);
    }

    @PostMapping("/racks")
    @PreAuthorize("hasRole('ADMIN')")
    public Rack createRack(@Valid @RequestBody RackRequest req) {
        return catalogService.createRack(req);
    }

    @PutMapping("/racks/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Rack updateRack(@PathVariable Long id, @Valid @RequestBody RackRequest req) {
        return catalogService.updateRack(id, req);
    }

    @DeleteMapping("/racks/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<MessageResponse> deleteRack(@PathVariable Long id) {
        catalogService.deleteRack(id);
        return ResponseEntity.ok(new MessageResponse("Rak berhasil dihapus!"));
    }

    // --- Book Endpoints ---
    @GetMapping("/books")
    public List<Book> getAllBooks(@RequestParam(required = false) String title) {
        return (title != null && !title.isEmpty()) ? catalogService.searchBooksByTitle(title)
                : catalogService.getAllBooks();
    }

    @GetMapping("/books/{id}")
    public Book getBookById(@PathVariable Long id) {
        return catalogService.getBookById(id);
    }

    @PostMapping(value = "/books", consumes = { MediaType.MULTIPART_FORM_DATA_VALUE })
    @PreAuthorize("hasRole('ADMIN')")
    public Book createBookWithCover(
            @RequestPart("bookData") String bookDataJson,
            @RequestPart(value = "file", required = false) MultipartFile file) throws IOException {

        BookRequest bookRequest = objectMapper.readValue(bookDataJson, BookRequest.class);
        return catalogService.createBookWithCover(bookRequest, file);
    }

    @PutMapping("/books/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Book updateBook(@PathVariable Long id, @Valid @RequestBody BookRequest req) {
        return catalogService.updateBook(id, req);
    }

    @PostMapping("/books/{id}/cover")
    @PreAuthorize("hasRole('ADMIN')")
    public Book uploadCover(@PathVariable Long id, @RequestParam("file") MultipartFile file) {
        return catalogService.updateBookCover(id, file);
    }

    @PatchMapping("/books/{id}/stock")
    @PreAuthorize("hasRole('ADMIN')")
    public Book updateStock(@PathVariable Long id, @RequestBody Map<String, Integer> payload) {
        Integer newStock = payload.get("stock");
        if (newStock == null)
            throw new IllegalArgumentException("Payload harus berisi key 'stock'");
        return catalogService.updateBookStock(id, newStock);
    }

    @PatchMapping("/books/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public Book setStatus(@PathVariable Long id, @RequestBody Map<String, Boolean> payload) {
        Boolean isActive = payload.get("isActive");
        if (isActive == null)
            throw new IllegalArgumentException("Payload harus berisi key 'isActive'");
        return catalogService.setBookStatus(id, isActive);
    }
}