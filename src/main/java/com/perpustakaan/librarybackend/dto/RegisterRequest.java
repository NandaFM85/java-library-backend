package com.perpustakaan.librarybackend.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

// File: RegisterRequest.java
@Data
public class RegisterRequest {
    @NotBlank
    @Size(min = 3, max = 50)
    private String fullName;

    @NotBlank
    @Size(min = 3, max = 20)
    private String username;

    @NotBlank
    @Email
    private String email;

    @NotBlank
    @Size(min = 6, max = 40)
    private String password;
}