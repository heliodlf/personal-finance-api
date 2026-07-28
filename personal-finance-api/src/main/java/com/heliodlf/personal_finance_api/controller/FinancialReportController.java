package com.heliodlf.personal_finance_api.controller;

import com.heliodlf.personal_finance_api.service.FinancialReportService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;

@RestController
@RequestMapping("/relatorios")
public class FinancialReportController {

    private final FinancialReportService financialReportService;

    public FinancialReportController(FinancialReportService financialReportService) {
        this.financialReportService = financialReportService;
    }

    @GetMapping("/receitas")
    public BigDecimal calcularReceitas() {
        return financialReportService.calcularReceitas();
    }

    @GetMapping("/despesas")
    public BigDecimal calcularDespesas() {
        return financialReportService.calcularDespesas();
    }

    @GetMapping("/saldo")
    public BigDecimal calcularSaldo() {
        return financialReportService.calcularSaldo();
    }
}