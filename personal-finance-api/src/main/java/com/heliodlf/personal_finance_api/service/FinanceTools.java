package com.heliodlf.personal_finance_api.service;

import com.heliodlf.personal_finance_api.model.TipoTransacao;
import com.heliodlf.personal_finance_api.model.Transaction;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;

@Component
public class FinanceTools {

    private final FinancialReportService financialReportService;
    private final TransactionService transactionService;

    public FinanceTools(FinancialReportService financialReportService, TransactionService transactionService) {
        this.financialReportService = financialReportService;
        this.transactionService = transactionService;
    }

    @Tool(description = "Calcula o saldo financeiro atual do usuário")
    public BigDecimal consultarSaldo(){
        return financialReportService.calcularSaldo();
    }

    @Tool(description = "Calcula o total de receitas cadastradas")
    public  BigDecimal consultarReceitas(){
        return financialReportService.calcularReceitas();
    }

    @Tool(description = "Calcula o total das despesas cadastradas")
    public BigDecimal consultarDespesas(){
        return financialReportService.calcularDespesas();
        }

    @Tool(description = """
            Cadastrar uma nova transação financeira.
            Use RECEITA para entradas de dinheiro e DESPESA para gastos.
            A data deve estar no formato AAAA-MM-DD.
            """)
    public String cadastrarTransacao(
            String descricao,
            BigDecimal valor,
            TipoTransacao tipo,
            String categoria,
            LocalDate data) {

        Transaction transaction = new Transaction();

        transaction.setDescription(descricao);
        transaction.setAmount(valor);
        transaction.setType(tipo);
        transaction.setCategory(categoria);
        transaction.setDate(data);

        Transaction salva = transactionService.criarTransaction(transaction);

        return "Transação cadastrada com sucesso. ID: " +  salva.getId();
    }
}
