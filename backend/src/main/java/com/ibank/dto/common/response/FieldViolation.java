package com.ibank.dto.common.response;

public record FieldViolation(
        String field,
        String message
) {}
