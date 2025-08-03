package com.perpustakaan.librarybackend.repository;

import com.perpustakaan.librarybackend.model.User;
import com.perpustakaan.librarybackend.model.Visit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface VisitRepository extends JpaRepository<Visit, Long> {
    Optional<Visit> findTopByUserAndCheckOutTimeIsNullOrderByCheckInTimeDesc(User user);
}
