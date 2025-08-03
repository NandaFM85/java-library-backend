package com.perpustakaan.librarybackend.service;

import com.perpustakaan.librarybackend.dto.BookRequest;
import com.perpustakaan.librarybackend.dto.RackRequest;
import com.perpustakaan.librarybackend.model.Book;
import com.perpustakaan.librarybackend.model.Rack;
import com.perpustakaan.librarybackend.repository.BookRepository;
import com.perpustakaan.librarybackend.repository.RackRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.util.List;

@Service
@Transactional
public class CatalogService {

    @Autowired
    private BookRepository bookRepository;
    @Autowired
    private RackRepository rackRepository;
    @Autowired
    private FileStorageService fileStorageService;

    // --- Logika untuk Rak ---
    public Rack createRack(RackRequest req) {
        Rack rack = new Rack();
        rack.setGenre(req.getGenre());
        rack.setDescription(req.getDescription());
        return rackRepository.save(rack);
    }

    public Rack updateRack(Long id, RackRequest req) {
        Rack rack = rackRepository.findById(id).orElseThrow(() -> new RuntimeException("Rak tidak ditemukan"));
        rack.setGenre(req.getGenre());
        rack.setDescription(req.getDescription());
        return rackRepository.save(rack);
    }

    public void deleteRack(Long id) {
        if (!bookRepository.findByRackId(id).isEmpty()) {
            throw new RuntimeException("Tidak bisa menghapus rak karena masih ada buku di dalamnya.");
        }
        rackRepository.deleteById(id);
    }

    public List<Rack> getAllRacks() {
        return rackRepository.findAll();
    }

    public Rack getRackById(Long id) {
        return rackRepository.findById(id).orElseThrow(() -> new RuntimeException("Rak tidak ditemukan"));
    }

    // --- Logika untuk Buku ---
    public Book createBookWithCover(BookRequest req, MultipartFile file) {
        Rack rack = rackRepository.findById(req.getRackId())
                .orElseThrow(() -> new RuntimeException("Rak tidak ditemukan"));
        Book book = new Book();
        book.setTitle(req.getTitle());
        book.setAuthor(req.getAuthor());
        book.setPublisher(req.getPublisher());
        book.setPublicationYear(req.getPublicationYear());
        book.setStock(req.getStock());
        book.setRack(rack);

        if (file != null && !file.isEmpty()) {
            String filename = fileStorageService.store(file, "covers");
            String uri = ServletUriComponentsBuilder.fromCurrentContextPath().path("/uploads/covers/").path(filename)
                    .toUriString();
            book.setCoverImageUrl(uri);
        }

        return bookRepository.save(book);
    }

    public Book updateBook(Long id, BookRequest req) {
        Book book = bookRepository.findById(id).orElseThrow(() -> new RuntimeException("Buku tidak ditemukan"));
        Rack rack = rackRepository.findById(req.getRackId())
                .orElseThrow(() -> new RuntimeException("Rak tidak ditemukan"));
        book.setTitle(req.getTitle());
        book.setAuthor(req.getAuthor());
        book.setPublisher(req.getPublisher());
        book.setPublicationYear(req.getPublicationYear());
        book.setStock(req.getStock());
        book.setRack(rack);
        return bookRepository.save(book);
    }

    public Book updateBookCover(Long id, MultipartFile file) {
        Book book = bookRepository.findById(id).orElseThrow(() -> new RuntimeException("Buku tidak ditemukan"));
        String filename = fileStorageService.store(file, "covers");
        String uri = ServletUriComponentsBuilder.fromCurrentContextPath().path("/uploads/covers/").path(filename)
                .toUriString();
        book.setCoverImageUrl(uri);
        return bookRepository.save(book);
    }

    public Book updateBookStock(Long id, int newStock) {
        Book book = bookRepository.findById(id).orElseThrow(() -> new RuntimeException("Buku tidak ditemukan"));
        if (newStock < 0)
            throw new IllegalArgumentException("Stok tidak boleh negatif.");
        book.setStock(newStock);
        return bookRepository.save(book);
    }

    public Book setBookStatus(Long id, boolean isActive) {
        Book book = bookRepository.findById(id).orElseThrow(() -> new RuntimeException("Buku tidak ditemukan"));
        book.setActive(isActive);
        return bookRepository.save(book);
    }

    public List<Book> getAllBooks() {
        return bookRepository.findAll();
    }

    public List<Book> searchBooksByTitle(String title) {
        return bookRepository.findByTitleContainingIgnoreCase(title);
    }

    public Book getBookById(Long id) {
        return bookRepository.findById(id).orElseThrow(() -> new RuntimeException("Buku tidak ditemukan"));
    }
}