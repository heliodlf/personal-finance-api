package com.heliodlf.personal_finance_api.controller;

import com.heliodlf.personal_finance_api.dto.SaldoResponseDTO;
import com.heliodlf.personal_finance_api.service.FinancialReportService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;

@Tag(
        name = "Relatórios",
        description = "Cálculos consolidados de receitas, despesas e saldo"
)
@RestController
@RequestMapping("/relatorios")
public class FinancialReportController {

    private final FinancialReportService financialReportService;

    public FinancialReportController(FinancialReportService financialReportService) {
        this.financialReportService = financialReportService;
    }

    @GetMapping("/receitas")
    @Operation(summary = "Calcula o total de receitas")
    public BigDecimal calcularReceitas() {
        return financialReportService.calcularReceitas();
    }

    @GetMapping("/despesas")
    @Operation(summary = "Calcula o total de despesas")
    public BigDecimal calcularDespesas() {
        return financialReportService.calcularDespesas();
    }

    @GetMapping("/saldo")
    @Operation(summary = "Calcula o saldo consolidado")
    public ResponseEntity<SaldoResponseDTO> calcularSaldo() {
        BigDecimal saldo = financialReportService.calcularSaldo();
        return ResponseEntity.ok(new SaldoResponseDTO(saldo));
    }
}