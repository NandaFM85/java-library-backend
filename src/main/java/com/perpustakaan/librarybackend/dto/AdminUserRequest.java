package com.perpustakaan.librarybackend.dto;

import com.perpustakaan.librarybackend.model.User;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class AdminUserRequest {
    @NotBlank
    @Size(min = 3, max = 50)
    private String fullName;

    @NotBlank
    @Size(min = 3, max = 20)
    private String username;

    @NotBlank
    @Email
    private String email;

    // Password hanya wajib saat membuat user baru
    @Size(min = 6, max = 40)
    private String password;

    private String address;

    @NotNull
    private User.Role role;
}