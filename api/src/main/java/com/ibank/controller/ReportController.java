package com.ibank.controller;

import com.ibank.dto.report.response.DashboardResponse;
import com.ibank.dto.report.response.ReportResponse;
import com.ibank.security.AuthenticatedUser;
import com.ibank.service.ReportService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
@Tag(name = "Dashboard & Reports", description = "Resumo da home e relatórios de gastos")
public class ReportController {

    private final ReportService reportService;

    @GetMapping("/dashboard")
    @Operation(summary = "Tudo que a home precisa em uma chamada")
    public DashboardResponse dashboard(@AuthenticationPrincipal AuthenticatedUser user) {
        return reportService.dashboard(user.id());
    }

    @GetMapping("/reports")
    @Operation(summary = "Entradas x saídas por mês e gastos por categoria (1 a 12 meses)")
    public ReportResponse report(
            @AuthenticationPrincipal AuthenticatedUser user,
            @RequestParam(defaultValue = "6") int months) {
        return reportService.report(user.id(), months);
    }
}
