package com.perpustakaan.librarybackend.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class LoanRequest {
    @NotNull(message = "ID Buku tidak boleh kosong")
    private Long bookId;
}