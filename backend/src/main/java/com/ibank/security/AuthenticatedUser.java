package com.ibank.security;

/** Principal colocado no SecurityContext apos validar o JWT. */
public record AuthenticatedUser(
        Long id,
        String email,
        String role
) {
}
