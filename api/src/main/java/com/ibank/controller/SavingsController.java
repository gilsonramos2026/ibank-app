package com.ibank.controller;


import com.ibank.dto.savings.request.OpenSavingsRequest;
import com.ibank.dto.savings.response.CloseSavingsResponse;
import com.ibank.dto.savings.response.InterestRateResponse;
import com.ibank.dto.savings.response.SavingsResponse;
import com.ibank.security.AuthenticatedUser;
import com.ibank.service.InterestRateService;
import com.ibank.service.SavingsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
@Tag(name = "Savings", description = "Poupança/depósito a prazo e tabela de juros")
public class SavingsController {

    private final SavingsService savingsService;
    private final InterestRateService interestRateService;

    @GetMapping("/interest-rates")
    @SecurityRequirements
    @Operation(summary = "Tabela de juros por prazo (público)")
    public List<InterestRateResponse> rates() {
        return interestRateService.list();
    }

    @GetMapping("/savings")
    @Operation(summary = "Lista os depósitos do usuário")
    public List<SavingsResponse> list(@AuthenticationPrincipal AuthenticatedUser user) {
        return savingsService.list(user.id());
    }

    @GetMapping("/savings/{id}")
    @Operation(summary = "Detalhe de um depósito")
    public SavingsResponse get(@AuthenticationPrincipal AuthenticatedUser user, @PathVariable Long id) {
        return savingsService.get(user.id(), id);
    }

    @PostMapping("/savings")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Abre um depósito a prazo debitando uma conta")
    public SavingsResponse open(
            @AuthenticationPrincipal AuthenticatedUser user,
            @Valid @RequestBody OpenSavingsRequest request) {
        return savingsService.open(user.id(), request);
    }

    @PostMapping("/savings/{id}/close")
    @Operation(summary = "Resgata o depósito (juros reduzidos se antes do vencimento)")
    public CloseSavingsResponse close(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable Long id) {
        return savingsService.close(user.id(), id);
    }
}
