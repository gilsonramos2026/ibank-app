package com.ibank.controller;

import com.ibank.dto.deposit.request.DepositRequest;
import com.ibank.dto.deposit.response.DepositResponse;
import com.ibank.security.AuthenticatedUser;
import com.ibank.service.DepositService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/deposits")
@RequiredArgsConstructor
@Tag(name = "Deposits", description = "Adicionar dinheiro a uma conta")
public class DepositController {

    private final DepositService depositService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Deposita dinheiro em uma conta própria (simulado)")
    public DepositResponse deposit(
            @AuthenticationPrincipal AuthenticatedUser user,
            @Valid @RequestBody DepositRequest request
    ) {
        return depositService.deposit(user.id(), request);
    }

    @GetMapping
    @Operation(summary = "Últimos depósitos")
    public List<DepositResponse> list(@AuthenticationPrincipal AuthenticatedUser user) {
        return depositService.list(user.id());
    }
}