package com.ibank.dto;

import org.springframework.data.domain.Page;

import java.time.Instant;
import java.util.List;

public final class CommonDto {
    private CommonDto() {}

    public record MessageResponse(String message) {}

    public record FieldViolation(String field, String message) {}

    public record ApiError(
            Instant timestamp,
            int status,
            String error,
            String message,
            String path,
            List<FieldViolation> violations
    ) {
        public ApiError {
            violations = violations == null ? List.of() : List.copyOf(violations);
        }

        public static ApiError of(int status, String error, String message, String path) {
            return new ApiError(Instant.now(), status, error, message, path, List.of());
        }
    }

    public record PageResponse<T>(
            List<T> content,
            int page,
            int size,
            long totalElements,
            int totalPages,
            boolean last
    ) {
        public PageResponse {
            content = content == null ? List.of() : List.copyOf(content);
        }

        public static <T> PageResponse<T> from(Page<T> p) {
            return new PageResponse<>(
                    p.getContent(),
                    p.getNumber(),
                    p.getSize(),
                    p.getTotalElements(),
                    p.getTotalPages(),
                    p.isLast()
            );
        }
    }
}