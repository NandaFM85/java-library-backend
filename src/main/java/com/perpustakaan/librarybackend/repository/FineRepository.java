package com.perpustakaan.librarybackend.repository;

import com.perpustakaan.librarybackend.model.Fine;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface FineRepository extends JpaRepository<Fine, Long> {
    List<Fine> findByStatus(Fine.FineStatus status);
}