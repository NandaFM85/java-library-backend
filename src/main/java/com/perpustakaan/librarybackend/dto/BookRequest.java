package com.perpustakaan.librarybackend.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class BookRequest {
    @NotBlank(message = "Judul tidak boleh kosong")
    private String title;
    @NotBlank(message = "Penulis tidak boleh kosong")
    private String author;
    private String publisher;
    private Integer publicationYear;
    @NotNull(message = "Stok tidak boleh kosong")
    @Min(value = 0, message = "Stok tidak boleh negatif")
    private int stock;
    @NotNull(message = "ID Rak tidak boleh kosong")
    private Long rackId;
}