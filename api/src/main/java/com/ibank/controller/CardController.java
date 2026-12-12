package com.ibank.controller;

import com.ibank.dto.card.request.IssueCardRequest;
import com.ibank.dto.card.request.LockRequest;
import com.ibank.dto.card.request.RepayRequest;
import com.ibank.dto.card.response.CardResponse;
import com.ibank.security.AuthenticatedUser;
import com.ibank.service.CardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/cards")
@RequiredArgsConstructor
@Tag(name = "Cards", description = "Cartoes de debito/credito")
public class CardController {

    private final CardService cardService;

    @GetMapping
    @Operation(summary = "Lista os cartoes")
    public List<CardResponse> list(@AuthenticationPrincipal AuthenticatedUser user) {
        return cardService.list(user.id());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Detalhe do cartao")
    public CardResponse get(@AuthenticationPrincipal AuthenticatedUser user, @PathVariable Long id) {
        return cardService.get(user.id(), id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Emite um novo cartao vinculado a uma conta")
    public CardResponse issue(
            @AuthenticationPrincipal AuthenticatedUser user,
            @Valid @RequestBody IssueCardRequest request
    ) {
        return cardService.issue(user.id(), request);
    }

    @PatchMapping("/{id}/lock")
    @Operation(summary = "Bloqueia ou desbloqueia o cartao")
    public CardResponse lock(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable Long id,
            @Valid @RequestBody LockRequest request
    ) {
        return cardService.setLocked(user.id(), id, request.locked());
    }

    @PostMapping("/{id}/repay")
    @Operation(summary = "Paga a fatura do cartao de credito a partir de uma conta")
    public CardResponse repay(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable Long id,
            @Valid @RequestBody RepayRequest request
    ) {
        return cardService.repay(user.id(), id, request);
    }
}
