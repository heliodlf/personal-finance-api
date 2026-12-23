package com.heliodlf.personal_finance_api.service;

import com.heliodlf.personal_finance_api.model.TipoTransacao;
import com.heliodlf.personal_finance_api.model.Transaction;
import com.heliodlf.personal_finance_api.repository.TransactionRepository;
import com.heliodlf.personal_finance_api.strategy.DespesaStrategy;
import com.heliodlf.personal_finance_api.strategy.ReceitaStrategy;
import com.heliodlf.personal_finance_api.strategy.SaldoStrategy;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FinancialReportServiceTest {

    @Mock
    private TransactionRepository repository;

    @Mock
    private ReceitaStrategy receitaStrategy;

    @Mock
    private DespesaStrategy despesaStrategy;

    @Mock
    private SaldoStrategy saldoStrategy;

    @InjectMocks
    private FinancialReportService financialReportService;

    private List<Transaction> criarListaExemplo() {
        Transaction t = new Transaction();
        t.setId(1L);
        t.setDescription("Salário");
        t.setAmount(new BigDecimal("3000.00"));
        t.setType(TipoTransacao.RECEITA);
        t.setCategory("Trabalho");
        t.setDate(LocalDate.of(2026, 1, 5));
        return List.of(t);
    }

    @Test
    void deveCalcularReceitasDelegandoParaStrategy() {
        List<Transaction> transacoes = criarListaExemplo();
        when(repository.findAll()).thenReturn(transacoes);
        when(receitaStrategy.calcular(transacoes)).thenReturn(new BigDecimal("3000.00"));

        BigDecimal resultado = financialReportService.calcularReceitas();

        assertEquals(new BigDecimal("3000.00"), resultado);
        verify(repository).findAll();
        verify(receitaStrategy).calcular(transacoes);
    }

    @Test
    void deveCalcularDespesasDelegandoParaStrategy() {
        List<Transaction> transacoes = criarListaExemplo();
        when(repository.findAll()).thenReturn(transacoes);
        when(despesaStrategy.calcular(transacoes)).thenReturn(new BigDecimal("450.00"));

        BigDecimal resultado = financialReportService.calcularDespesas();

        assertEquals(new BigDecimal("450.00"), resultado);
        verify(repository).findAll();
        verify(despesaStrategy).calcular(transacoes);
    }

    @Test
    void deveCalcularSaldoDelegandoParaStrategy() {
        List<Transaction> transacoes = criarListaExemplo();
        when(repository.findAll()).thenReturn(transacoes);
        when(saldoStrategy.calcular(transacoes)).thenReturn(new BigDecimal("2550.00"));

        BigDecimal resultado = financialReportService.calcularSaldo();

        assertEquals(new BigDecimal("2550.00"), resultado);
        verify(repository).findAll();
        verify(saldoStrategy).calcular(transacoes);
    }
}
