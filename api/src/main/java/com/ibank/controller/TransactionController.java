package com.ibank.controller;

import com.ibank.dto.common.response.PageResponse;
import com.ibank.dto.transaction.request.TransactionFilter;
import com.ibank.dto.transaction.response.TransactionResponse;
import com.ibank.security.AuthenticatedUser;
import com.ibank.service.TransactionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/transactions")
@RequiredArgsConstructor
@Validated
@Tag(name = "Transactions", description = "Historico e extrato")
public class TransactionController {

    private final TransactionService transactionService;

    @GetMapping
    @Operation(summary = "Historico paginado com filtros (conta, tipo, direcao, categoria, periodo, busca)")
    public PageResponse<TransactionResponse> search(
            @AuthenticationPrincipal AuthenticatedUser user,
            @Valid @ParameterObject TransactionFilter filter,
            @ParameterObject Pageable pageable
    ) {
        return transactionService.search(user.id(), filter, pageable);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Detalhe de um lancamento")
    public TransactionResponse get(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable @Positive(message = "O ID da transacao deve ser maior que zero") Long id
    ) {
        return transactionService.get(user.id(), id);
    }
}