package com.novex.auth;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record LoginRequest(
    @NotBlank(message = "Please enter your email.") @Size(max = 150) String email,
    @NotBlank(message = "Please enter your password.") @Size(max = 200) String password) {

    public LoginRequest {
        email = email == null ? null : email.strip();
    }
}