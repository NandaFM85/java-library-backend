package com.perpustakaan.librarybackend.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class UserProfileUpdateRequest {
    @Size(min = 3, max = 50)
    private String fullName;

    @Email
    private String email;

    private String address;

    private String profilePictureUrl;
}