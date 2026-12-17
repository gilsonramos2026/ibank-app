package com.ibank.controller;

import com.ibank.dto.topUp.request.TopupRequest;
import com.ibank.dto.topUp.response.CarrierResponse;
import com.ibank.dto.topUp.response.TopupResponse;
import com.ibank.security.AuthenticatedUser;
import com.ibank.service.TopupService;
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
@RequestMapping("/api/v1/topups")
@RequiredArgsConstructor
@Tag(name = "Mobile top-up", description = "Recarga de celular")
public class TopupController {

    private final TopupService topupService;

    @GetMapping("/carriers")
    @Operation(summary = "Operadoras disponiveis")
    public List<CarrierResponse> carriers() {
        return topupService.carriers();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Recarrega um numero de celular")
    public TopupResponse topup(
            @AuthenticationPrincipal AuthenticatedUser user,
            @Valid @RequestBody TopupRequest request
    ) {
        return topupService.topup(user.id(), request);
    }
}
