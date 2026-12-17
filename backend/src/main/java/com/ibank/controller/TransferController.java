package com.ibank.controller;

import com.ibank.dto.transfer.request.ConfirmTransferRequest;
import com.ibank.dto.transfer.request.TransferRequest;
import com.ibank.dto.transfer.response.TransferResponse;
import com.ibank.security.AuthenticatedUser;
import com.ibank.service.TransferService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/transfers")
@RequiredArgsConstructor
@Tag(name = "Transfers", description = "Transferencias em 2 passos: criar (gera OTP) e confirmar")
public class TransferController {

    private final TransferService transferService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Passo 1: cria a transferencia pendente e gera o OTP")
    public TransferResponse initiate(
            @AuthenticationPrincipal AuthenticatedUser user,
            @Valid @RequestBody TransferRequest request
    ) {
        return transferService.initiate(user.id(), request);
    }

    @PostMapping("/{id}/confirm")
    @Operation(summary = "Passo 2: confirma com o OTP e executa a transferencia")
    public TransferResponse confirm(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable Long id,
            @Valid @RequestBody ConfirmTransferRequest request
    ) {
        return transferService.confirm(user.id(), id, request.otp());
    }

    @PostMapping("/{id}/resend-otp")
    @Operation(summary = "Gera um novo OTP para a transferencia pendente")
    public TransferResponse resend(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable Long id
    ) {
        return transferService.resendOtp(user.id(), id);
    }

    @PostMapping("/{id}/cancel")
    @Operation(summary = "Cancela a transferencia pendente")
    public TransferResponse cancel(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable Long id
    ) {
        return transferService.cancel(user.id(), id);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consulta uma transferencia")
    public TransferResponse get(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable Long id
    ) {
        return transferService.get(user.id(), id);
    }
}