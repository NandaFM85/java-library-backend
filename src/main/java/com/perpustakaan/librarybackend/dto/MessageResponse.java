package com.perpustakaan.librarybackend.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class MessageResponse {
    private String message;

    public MessageResponse(String message) {
        this.message = message;
    }
}