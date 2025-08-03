package com.perpustakaan.librarybackend.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class VisitRequest {
    @NotNull(message = "ID Pengguna tidak boleh kosong")
    private Long userId;
}
