package com.ibank.dto.user.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record UpdateLanguageRequest(
        @NotBlank
        @Pattern(regexp = "en|pt|es", message = "supported languages: en, pt, es")
        String language
) {}
