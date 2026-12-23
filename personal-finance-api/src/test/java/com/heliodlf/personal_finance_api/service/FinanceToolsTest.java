package com.heliodlf.personal_finance_api.service;

import com.heliodlf.personal_finance_api.model.TipoTransacao;
import com.heliodlf.personal_finance_api.model.Transaction;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FinanceToolsTest {

    @Mock
    private FinancialReportService financialReportService;

    @Mock
    private TransactionService transactionService;

    @InjectMocks
    private FinanceTools financeTools;

    private Transaction criarTransacao(Long id, String desc, String valor, TipoTransacao tipo, String cat, LocalDate data) {
        Transaction t = new Transaction();
        t.setId(id);
        t.setDescription(desc);
        t.setAmount(new BigDecimal(valor));
        t.setType(tipo);
        t.setCategory(cat);
        t.setDate(data);
        return t;
    }

    @Test
    void deveConsultarTotaisDoRelatorio() {
        when(financialReportService.calcularSaldo()).thenReturn(new BigDecimal("1000.00"));
        when(financialReportService.calcularReceitas()).thenReturn(new BigDecimal("2500.00"));
        when(financialReportService.calcularDespesas()).thenReturn(new BigDecimal("1500.00"));

        assertEquals(new BigDecimal("1000.00"), financeTools.consultarSaldo());
        assertEquals(new BigDecimal("2500.00"), financeTools.consultarReceitas());
        assertEquals(new BigDecimal("1500.00"), financeTools.consultarDespesas());
    }

    @Test
    void deveCadastrarTransacaoValida() {
        Transaction salva = criarTransacao(
                7L, "Uber", "50.00", TipoTransacao.DESPESA, "Transporte", LocalDate.of(2026, 3, 10)
        );
        when(transactionService.criarTransaction(any(Transaction.class))).thenReturn(salva);

        String resposta = financeTools.cadastrarTransacao(
                "  Uber  ",
                new BigDecimal("50.00"),
                TipoTransacao.DESPESA,
                " Transporte ",
                LocalDate.of(2026, 3, 10)
        );

        assertEquals("Transação cadastrada com sucesso. ID: 7", resposta);
        verify(transactionService).criarTransaction(any(Transaction.class));
    }

    @Test
    void deveRecusarCadastroComParametrosInvalidos() {
        assertTrue(financeTools.cadastrarTransacao("", BigDecimal.TEN, TipoTransacao.DESPESA, "Cat", LocalDate.now())
                .contains("descrição"));
        assertTrue(financeTools.cadastrarTransacao("Uber", BigDecimal.ZERO, TipoTransacao.DESPESA, "Cat", LocalDate.now())
                .contains("maior que zero"));
        assertTrue(financeTools.cadastrarTransacao("Uber", BigDecimal.TEN, null, "Cat", LocalDate.now())
                .contains("tipo"));
        assertTrue(financeTools.cadastrarTransacao("Uber", BigDecimal.TEN, TipoTransacao.DESPESA, " ", LocalDate.now())
                .contains("categoria"));
        assertTrue(financeTools.cadastrarTransacao("Uber", BigDecimal.TEN, TipoTransacao.DESPESA, "Cat", null)
                .contains("data"));

        verify(transactionService, never()).criarTransaction(any());
    }

    @Test
    void deveListarTransacoesMaisRecentesPrimeiro() {
        Transaction antiga = criarTransacao(1L, "Antiga", "10.00", TipoTransacao.DESPESA, "Outros", LocalDate.of(2026, 1, 1));
        Transaction recente = criarTransacao(2L, "Recente", "100.00", TipoTransacao.RECEITA, "Salário", LocalDate.of(2026, 3, 1));
        when(transactionService.listarTransactions()).thenReturn(List.of(antiga, recente));

        String resultado = financeTools.listarTransacoes();

        assertTrue(resultado.indexOf("ID 2") < resultado.indexOf("ID 1"));
    }

    @Test
    void deveFiltrarECalcularResumoPorCategoria() {
        Transaction t1 = criarTransacao(1L, "Mercado", "200.00", TipoTransacao.DESPESA, "Alimentação", LocalDate.of(2026, 3, 2));
        Transaction t2 = criarTransacao(2L, "Vale", "500.00", TipoTransacao.RECEITA, "alimentação", LocalDate.of(2026, 3, 1));
        Transaction t3 = criarTransacao(3L, "Uber", "40.00", TipoTransacao.DESPESA, "Transporte", LocalDate.of(2026, 3, 2));
        when(transactionService.listarTransactions()).thenReturn(List.of(t1, t2, t3));

        String resumo = financeTools.consultarPorCategoria("Alimentação");

        assertTrue(resumo.contains("Receitas: R$ 500.00"));
        assertTrue(resumo.contains("Despesas: R$ 200.00"));
        assertTrue(resumo.contains("Saldo: R$ 300.00"));
        assertTrue(resumo.contains("Mercado"));
        assertTrue(!resumo.contains("Uber"));
    }

    @Test
    void deveValidarEFiltrarPorPeriodo() {
        assertTrue(financeTools.consultarPorPeriodo(null, LocalDate.now()).contains("AAAA-MM-DD"));
        assertTrue(financeTools.consultarPorPeriodo(
                LocalDate.of(2026, 4, 1), LocalDate.of(2026, 3, 1)
        ).contains("não pode ser posterior"));

        Transaction fora = criarTransacao(1L, "Fora", "100.00", TipoTransacao.DESPESA, "Outros", LocalDate.of(2026, 1, 1));
        Transaction dentro = criarTransacao(2L, "Dentro", "250.00", TipoTransacao.RECEITA, "Freela", LocalDate.of(2026, 3, 15));
        when(transactionService.listarTransactions()).thenReturn(List.of(fora, dentro));

        String resumo = financeTools.consultarPorPeriodo(
                LocalDate.of(2026, 3, 1),
                LocalDate.of(2026, 3, 31)
        );

        assertTrue(resumo.contains("Dentro"));
        assertTrue(!resumo.contains("Fora"));
        assertTrue(resumo.contains("Receitas: R$ 250.00"));
    }
}
