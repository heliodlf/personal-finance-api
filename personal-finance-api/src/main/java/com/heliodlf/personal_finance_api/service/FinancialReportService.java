package com.heliodlf.personal_finance_api.service;

import com.heliodlf.personal_finance_api.model.Transaction;
import com.heliodlf.personal_finance_api.repository.TransactionRepository;
import com.heliodlf.personal_finance_api.strategy.DespesaStrategy;
import com.heliodlf.personal_finance_api.strategy.ReceitaStrategy;
import com.heliodlf.personal_finance_api.strategy.SaldoStrategy;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
public class FinancialReportService {

    private final TransactionRepository repository;

    private final ReceitaStrategy receitaStrategy;
    private final DespesaStrategy despesasStrategy;
    private final SaldoStrategy saldoStrategy;

    public FinancialReportService(
            TransactionRepository repository,
            ReceitaStrategy receitaStrategy,
            DespesaStrategy despesasStrategy,
            SaldoStrategy saldoStrategy) {

        this.repository = repository;
        this.receitaStrategy = receitaStrategy;
        this.despesasStrategy = despesasStrategy;
        this.saldoStrategy = saldoStrategy;
    }

    public BigDecimal calcularReceitas() {
        List<Transaction> transacoes = repository.findAll();
        return receitaStrategy.calcular(transacoes);
    }

    public BigDecimal calcularDespesas() {
        List<Transaction> transacoes = repository.findAll();
        return despesasStrategy.calcular(transacoes);
    }

    public BigDecimal calcularSaldo() {
        List<Transaction> transacoes = repository.findAll();
        return saldoStrategy.calcular(transacoes);
    }
}