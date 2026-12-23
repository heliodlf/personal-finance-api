package com.heliodlf.personal_finance_api.strategy;

import com.heliodlf.personal_finance_api.model.TipoTransacao;
import com.heliodlf.personal_finance_api.model.Transaction;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TransactionStrategyTest {

    private ReceitaStrategy receitaStrategy;
    private DespesaStrategy despesaStrategy;
    private SaldoStrategy saldoStrategy;

    @BeforeEach
    void setUp() {
        receitaStrategy = new ReceitaStrategy();
        despesaStrategy = new DespesaStrategy();
        saldoStrategy = new SaldoStrategy(receitaStrategy, despesaStrategy);
    }

    private Transaction criarTransacao(String descricao, String valor, TipoTransacao tipo) {
        Transaction t = new Transaction();
        t.setDescription(descricao);
        t.setAmount(new BigDecimal(valor));
        t.setType(tipo);
        t.setCategory("Geral");
        t.setDate(LocalDate.of(2026, 1, 15));
        return t;
    }

    @Test
    void deveCalcularTotalDeReceitasIgnorandoDespesas() {
        List<Transaction> transacoes = List.of(
                criarTransacao("Salário", "5000.00", TipoTransacao.RECEITA),
                criarTransacao("Freelance", "1250.55", TipoTransacao.RECEITA),
                criarTransacao("Mercado", "450.25", TipoTransacao.DESPESA)
        );

        BigDecimal total = receitaStrategy.calcular(transacoes);

        assertEquals(new BigDecimal("6250.55"), total);
    }

    @Test
    void deveCalcularTotalDeDespesasIgnorandoReceitas() {
        List<Transaction> transacoes = List.of(
                criarTransacao("Salário", "5000.00", TipoTransacao.RECEITA),
                criarTransacao("Mercado", "350.50", TipoTransacao.DESPESA),
                criarTransacao("Uber", "49.75", TipoTransacao.DESPESA)
        );

        BigDecimal total = despesaStrategy.calcular(transacoes);

        assertEquals(new BigDecimal("400.25"), total);
    }

    @Test
    void deveCalcularSaldoPositivoENegativo() {
        List<Transaction> positivo = List.of(
                criarTransacao("Salário", "4000.00", TipoTransacao.RECEITA),
                criarTransacao("Aluguel", "1500.00", TipoTransacao.DESPESA)
        );

        List<Transaction> negativo = List.of(
                criarTransacao("Bônus", "200.00", TipoTransacao.RECEITA),
                criarTransacao("Conserto", "850.50", TipoTransacao.DESPESA)
        );

        assertEquals(new BigDecimal("2500.00"), saldoStrategy.calcular(positivo));
        assertEquals(new BigDecimal("-650.50"), saldoStrategy.calcular(negativo));
    }

    @Test
    void deveRetornarZeroParaListaVazia() {
        List<Transaction> vazia = List.of();

        assertEquals(BigDecimal.ZERO, receitaStrategy.calcular(vazia));
        assertEquals(BigDecimal.ZERO, despesaStrategy.calcular(vazia));
        assertEquals(BigDecimal.ZERO, saldoStrategy.calcular(vazia));
    }

    @Test
    void deveIgnorarTransacaoComTipoNuloNoCalculoDeSaldo() {
        List<Transaction> transacoes = List.of(
                criarTransacao("Salário", "1000.00", TipoTransacao.RECEITA),
                criarTransacao("Sem tipo", "300.00", null),
                criarTransacao("Café", "20.00", TipoTransacao.DESPESA)
        );

        assertEquals(new BigDecimal("980.00"), saldoStrategy.calcular(transacoes));
    }
}
