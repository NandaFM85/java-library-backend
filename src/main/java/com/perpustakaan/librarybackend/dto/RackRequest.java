package com.perpustakaan.librarybackend.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class RackRequest {
    @NotBlank(message = "Genre tidak boleh kosong")
    private String genre;
    private String description;
}