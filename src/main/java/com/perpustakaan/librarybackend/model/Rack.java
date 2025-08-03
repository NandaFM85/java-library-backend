// File: src/main/java/com/perpustakaan/librarybackend/model/Rack.java
package com.perpustakaan.librarybackend.model;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List; // PERUBAHAN: dari java.util.Set menjadi java.util.List

@Entity
@Table(name = "racks")
@Data
@NoArgsConstructor
public class Rack {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String genre;

    @Lob
    private String description;

    @OneToMany(mappedBy = "rack", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JsonManagedReference
    private List<Book> books; // PERUBAHAN: dari Set<Book> menjadi List<Book>
}
