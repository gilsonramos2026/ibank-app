package com.ibank.dto.user.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record UpdateProfileRequest(
        @NotBlank
        @Size(max = 100)
        String fullName,

        @Pattern(regexp = "^\\+?[0-9]{8,15}$", message = "invalid phone number")
        String phone,

        @Size(max = 255)
        String avatarUrl
) {}
