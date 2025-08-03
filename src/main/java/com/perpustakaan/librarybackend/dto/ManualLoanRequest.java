package com.perpustakaan.librarybackend.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ManualLoanRequest {
    @NotNull(message = "ID Pengguna tidak boleh kosong")
    private Long userId;

    @NotNull(message = "ID Buku tidak boleh kosong")
    private Long bookId;
}