package com.perpustakaan.librarybackend.controller;

import com.perpustakaan.librarybackend.dto.VisitRequest;
import com.perpustakaan.librarybackend.model.Visit;
import com.perpustakaan.librarybackend.service.VisitService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/visits")
@PreAuthorize("hasRole('ADMIN')") // Semua endpoint di sini hanya untuk admin
public class VisitController {

    @Autowired
    private VisitService visitService;

    @PostMapping("/check-in")
    public Visit checkIn(@Valid @RequestBody VisitRequest visitRequest) {
        return visitService.checkIn(visitRequest.getUserId());
    }

    @PostMapping("/check-out")
    public Visit checkOut(@Valid @RequestBody VisitRequest visitRequest) {
        return visitService.checkOut(visitRequest.getUserId());
    }

    @GetMapping
    public List<Visit> getAllVisits() {
        return visitService.getAllVisits();
    }
}