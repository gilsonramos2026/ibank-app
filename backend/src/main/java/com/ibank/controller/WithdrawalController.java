package com.ibank.controller;

import com.ibank.dto.withdrawal.request.WithdrawalRequest;
import com.ibank.dto.withdrawal.response.WithdrawalResponse;
import com.ibank.security.AuthenticatedUser;
import com.ibank.service.WithdrawalService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/withdrawals")
@RequiredArgsConstructor
@Tag(name = "Withdrawals", description = "Saque sem cartão com código")
public class WithdrawalController {

    private final WithdrawalService withdrawalService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Gera um código de saque (debita a conta imediatamente)")
    public WithdrawalResponse create(
            @AuthenticationPrincipal AuthenticatedUser user,
            @Valid @RequestBody WithdrawalRequest request) {
        return withdrawalService.create(user.id(), request);
    }

    @GetMapping
    @Operation(summary = "Lista os saques do usuário")
    public List<WithdrawalResponse> list(@AuthenticationPrincipal AuthenticatedUser user) {
        return withdrawalService.list(user.id());
    }

    @PostMapping("/{id}/cancel")
    @Operation(summary = "Cancela um saque pendente e estorna o valor")
    public WithdrawalResponse cancel(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable Long id) {
        return withdrawalService.cancel(user.id(), id);
    }
}
