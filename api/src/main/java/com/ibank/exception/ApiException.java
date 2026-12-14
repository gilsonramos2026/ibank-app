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
<<<<<<< HEAD
        return new ApiException(HttpStatus.BAD_REQUEST, message);
    }

    public static ApiException unauthorized(String message) {
        return new ApiException(HttpStatus.UNAUTHORIZED, message);
    }

    public static ApiException forbidden(String message) {
        return new ApiException(HttpStatus.FORBIDDEN, message);
    }

    public static ApiException notFound(String message) {
        return new ApiException(HttpStatus.NOT_FOUND, message);
    }

    public static ApiException conflict(String message) {
        return new ApiException(HttpStatus.CONFLICT, message);
    }

    public static ApiException unprocessable(String message) {
        return new ApiException(HttpStatus.UNPROCESSABLE_ENTITY, message);
    }
}
=======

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
>>>>>>> origin/main
