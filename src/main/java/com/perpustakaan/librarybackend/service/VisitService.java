package com.perpustakaan.librarybackend.service;

import com.perpustakaan.librarybackend.model.User;
import com.perpustakaan.librarybackend.model.Visit;
import com.perpustakaan.librarybackend.repository.UserRepository;
import com.perpustakaan.librarybackend.repository.VisitRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class VisitService {

    @Autowired
    private VisitRepository visitRepository;

    @Autowired
    private UserRepository userRepository;

    public Visit checkIn(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Pengguna dengan ID " + userId + " tidak ditemukan."));

        // Validasi: Pastikan pengguna belum check-in
        visitRepository.findTopByUserAndCheckOutTimeIsNullOrderByCheckInTimeDesc(user)
                .ifPresent(v -> {
                    throw new IllegalStateException("Pengguna ini sudah tercatat check-in dan belum check-out.");
                });

        Visit visit = new Visit();
        visit.setUser(user);
        visit.setCheckInTime(LocalDateTime.now());
        return visitRepository.save(visit);
    }

    public Visit checkOut(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Pengguna dengan ID " + userId + " tidak ditemukan."));

        // Cari kunjungan terakhir yang aktif untuk pengguna ini
        Visit visit = visitRepository.findTopByUserAndCheckOutTimeIsNullOrderByCheckInTimeDesc(user)
                .orElseThrow(() -> new IllegalStateException("Tidak ada catatan check-in aktif untuk pengguna ini."));

        visit.setCheckOutTime(LocalDateTime.now());
        return visitRepository.save(visit);
    }

    public List<Visit> getAllVisits() {
        return visitRepository.findAll();
    }
}