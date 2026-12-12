package com.ibank.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

/** Excecao de negocio que o GlobalExceptionHandler converte em resposta HTTP padronizada. */
@Getter
public class ApiException extends RuntimeException {

    private final HttpStatus status;

    public ApiException(HttpStatus status, String message) {
        super(message);
        this.status = status;
    }

    public static ApiException badRequest(String message) {

        return new BadRequestException(message);
    }

    public static ApiException unauthorized(String message) {

        return new UnauthorizedException(message);
    }

    public static ApiException forbidden(String message) {

        return new ForbiddenException(message);
    }

    public static ApiException notFound(String message) {

        return new ResourceNotFoundException(message);
    }

    public static ApiException conflict(String message) {

        return new ConflictException(message);
    }

    public static ApiException unprocessable(String message) {

        return new UnprocessableEntityException(message);
    }
}