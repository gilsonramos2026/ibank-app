package com.ibank.controller;

import com.ibank.dto.beneficiary.request.BeneficiaryRequest;
import com.ibank.dto.beneficiary.response.BeneficiaryResponse;
import com.ibank.security.AuthenticatedUser;
import com.ibank.service.BeneficiaryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/beneficiaries")
@RequiredArgsConstructor
@Tag(name = "Beneficiaries", description = "Favorecidos salvos")
public class BeneficiaryController {

    private final BeneficiaryService beneficiaryService;

    @GetMapping
    @Operation(summary = "Lista os favorecidos (favoritos primeiro)")
    public List<BeneficiaryResponse> list(@AuthenticationPrincipal AuthenticatedUser user) {
        return beneficiaryService.list(user.id());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Cadastra um favorecido")
    public BeneficiaryResponse create(
            @AuthenticationPrincipal AuthenticatedUser user,
            @Valid @RequestBody BeneficiaryRequest request
    ) {
        return beneficiaryService.create(user.id(), request);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualiza um favorecido")
    public BeneficiaryResponse update(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable Long id,
            @Valid @RequestBody BeneficiaryRequest request
    ) {
        return beneficiaryService.update(user.id(), id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Remove um favorecido")
    public void delete(@AuthenticationPrincipal AuthenticatedUser user, @PathVariable Long id) {
        beneficiaryService.delete(user.id(), id);
    }
}
