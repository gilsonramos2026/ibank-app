package com.ibank.controller;

import com.ibank.dto.account.request.CreateAccountRequest;
import com.ibank.dto.account.response.AccountLookupResponse;
import com.ibank.dto.account.response.AccountResponse;
import com.ibank.security.AuthenticatedUser;
import com.ibank.service.AccountService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/accounts")
@RequiredArgsConstructor
@Validated
@Tag(name = "Accounts", description = "Contas multi-moeda")
public class AccountController {

    private final AccountService accountService;

    @GetMapping
    @Operation(summary = "Lista as contas do usuario")
    public List<AccountResponse> list(@AuthenticationPrincipal AuthenticatedUser user) {
        return accountService.list(user.id());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Abre uma nova conta em uma moeda suportada")
    public AccountResponse create(
            @AuthenticationPrincipal AuthenticatedUser user,
            @Valid @RequestBody CreateAccountRequest request
    ) {
        return accountService.create(user.id(), request);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Detalhe de uma conta")
    public AccountResponse get(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable @Positive(message = "O ID da conta deve ser maior que zero") Long id
    ) {
        return accountService.get(user.id(), id);
    }

    @PostMapping("/{id}/close")
    @Operation(summary = "Encerra uma conta com saldo zero")
    public AccountResponse close(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable @Positive(message = "O ID da conta deve ser maior que zero") Long id
    ) {
        return accountService.close(user.id(), id);
    }

    @GetMapping("/lookup/{accountNumber}")
    @Operation(summary = "Consulta o titular de uma conta iBank antes de transferir")
    public AccountLookupResponse lookup(
            @PathVariable @NotBlank(message = "O numero da conta e obrigatorio") String accountNumber
    ) {
        return accountService.lookup(accountNumber);
    }
}