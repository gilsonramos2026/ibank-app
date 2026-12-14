package com.ibank.controller;

import com.ibank.domain.enums.BranchType;
import com.ibank.dto.branch.response.BranchResponse;
import com.ibank.service.BranchService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/branches")
@RequiredArgsConstructor
@Tag(name = "Branches", description = "Agências e caixas eletrônicos")
@SecurityRequirements
public class BranchController {

    private final BranchService branchService;

    @GetMapping
    @Operation(summary = "Busca agências/ATMs por tipo e texto (nome, endereço, cidade)")
    public List<BranchResponse> search(
            @RequestParam(required = false) BranchType type,
            @RequestParam(required = false) String q
            ) {
        return branchService.search(type, q);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Detalhe de uma agência/ATM")
    public BranchResponse get(@PathVariable Long id) {
        return branchService.get(id);
    }
}
