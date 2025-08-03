package com.perpustakaan.librarybackend.repository;

import com.perpustakaan.librarybackend.model.Rack;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface RackRepository extends JpaRepository<Rack, Long> {
}