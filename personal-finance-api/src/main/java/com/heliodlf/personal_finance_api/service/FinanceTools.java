package com.heliodlf.personal_finance_api.service;

import com.heliodlf.personal_finance_api.model.TipoTransacao;
import com.heliodlf.personal_finance_api.model.Transaction;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class FinanceTools {

    private static final int LIMITE_LISTAGEM = 20;

    private final FinancialReportService financialReportService;
    private final TransactionService transactionService;

    public FinanceTools(FinancialReportService financialReportService, TransactionService transactionService) {
        this.financialReportService = financialReportService;
        this.transactionService = transactionService;
    }

    @Tool(description = "Calcula o saldo financeiro atual do usuário")
    public BigDecimal consultarSaldo() {
        return financialReportService.calcularSaldo();
    }

    @Tool(description = "Calcula o total de receitas cadastradas")
    public BigDecimal consultarReceitas() {
        return financialReportService.calcularReceitas();
    }

    @Tool(description = "Calcula o total das despesas cadastradas")
    public BigDecimal consultarDespesas() {
        return financialReportService.calcularDespesas();
    }

    @Tool(description = "Lista as transações financeiras mais recentes cadastradas (até 20 registros).")
    public String listarTransacoes() {
        List<Transaction> transacoes = transactionService.listarTransactions().stream()
                .sorted(Comparator.comparing(Transaction::getDate, Comparator.nullsLast(Comparator.reverseOrder()))
                        .thenComparing(Transaction::getId, Comparator.nullsLast(Comparator.reverseOrder())))
                .limit(LIMITE_LISTAGEM)
                .toList();

        return formatarTransacoes(transacoes, "Nenhuma transação cadastrada.");
    }

    @Tool(description = "Lista transações e soma os valores de uma categoria específica (ex: Alimentação, Transporte).")
    public String consultarPorCategoria(String categoria) {
        if (categoria == null || categoria.isBlank()) {
            return "Informe uma categoria válida para consulta.";
        }

        String termo = categoria.trim().toLowerCase();

        List<Transaction> filtradas = transactionService.listarTransactions().stream()
                .filter(t -> t.getCategory() != null && t.getCategory().toLowerCase().contains(termo))
                .sorted(Comparator.comparing(Transaction::getDate, Comparator.nullsLast(Comparator.reverseOrder())))
                .toList();

        return formatarResumo("categoria '" + categoria.trim() + "'", filtradas);
    }

    @Tool(description = """
            Lista transações e calcula totais em um período de datas.
            As datas devem estar no formato AAAA-MM-DD.
            """)
    public String consultarPorPeriodo(LocalDate dataInicio, LocalDate dataFim) {
        if (dataInicio == null || dataFim == null) {
            return "Informe dataInicio e dataFim no formato AAAA-MM-DD.";
        }
        if (dataInicio.isAfter(dataFim)) {
            return "A data inicial não pode ser posterior à data final.";
        }

        List<Transaction> filtradas = transactionService.listarTransactions().stream()
                .filter(t -> t.getDate() != null
                        && !t.getDate().isBefore(dataInicio)
                        && !t.getDate().isAfter(dataFim))
                .sorted(Comparator.comparing(Transaction::getDate).reversed())
                .toList();

        return formatarResumo("período de " + dataInicio + " até " + dataFim, filtradas);
    }

    private String formatarTransacoes(List<Transaction> transacoes, String mensagemVazia) {
        if (transacoes.isEmpty()) {
            return mensagemVazia;
        }

        return transacoes.stream()
                .map(t -> String.format(
                        "- ID %d | %s | %s | %s | R$ %s | %s",
                        t.getId(),
                        t.getDate(),
                        t.getType(),
                        t.getCategory(),
                        t.getAmount(),
                        t.getDescription()
                ))
                .collect(Collectors.joining("\n"));
    }

    private String formatarResumo(String contexto, List<Transaction> transacoes) {
        if (transacoes.isEmpty()) {
            return "Nenhuma transação encontrada para " + contexto + ".";
        }

        BigDecimal receitas = transacoes.stream()
                .filter(t -> t.getType() == TipoTransacao.RECEITA && t.getAmount() != null)
                .map(Transaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal despesas = transacoes.stream()
                .filter(t -> t.getType() == TipoTransacao.DESPESA && t.getAmount() != null)
                .map(Transaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal saldo = receitas.subtract(despesas);

        return String.format(
                "Resumo para %s (%d transação(ões)):%nReceitas: R$ %s | Despesas: R$ %s | Saldo: R$ %s%n%s",
                contexto,
                transacoes.size(),
                receitas,
                despesas,
                saldo,
                formatarTransacoes(transacoes, "")
        );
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

        if (descricao == null || descricao.isBlank()) {
            return "Não foi possível cadastrar: a descrição é obrigatória.";
        }
        if (valor == null || valor.compareTo(BigDecimal.ZERO) <= 0) {
            return "Não foi possível cadastrar: o valor deve ser maior que zero.";
        }
        if (tipo == null) {
            return "Não foi possível cadastrar: o tipo (RECEITA ou DESPESA) é obrigatório.";
        }
        if (categoria == null || categoria.isBlank()) {
            return "Não foi possível cadastrar: a categoria é obrigatória.";
        }
        if (data == null) {
            return "Não foi possível cadastrar: a data (AAAA-MM-DD) é obrigatória.";
        }

        Transaction transaction = new Transaction();

        transaction.setDescription(descricao.trim());
        transaction.setAmount(valor);
        transaction.setType(tipo);
        transaction.setCategory(categoria.trim());
        transaction.setDate(data);

        Transaction salva = transactionService.criarTransaction(transaction);

        return "Transação cadastrada com sucesso. ID: " + salva.getId();
    }
}
