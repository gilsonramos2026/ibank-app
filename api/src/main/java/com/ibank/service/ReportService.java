package com.ibank.service;

import com.ibank.dto.report.response.DashboardResponse;
import com.ibank.dto.report.response.ReportResponse;

public interface ReportService {

    DashboardResponse dashboard(Long userId);

    /** Entradas x saidas por mes e gastos por categoria, convertidos para a moeda base. */
    ReportResponse report(Long userId, int months);
}
