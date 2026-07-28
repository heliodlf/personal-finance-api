package com.heliodlf.personal_finance_api.strategy;

import com.heliodlf.personal_finance_api.model.Transaction;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

@Component
public class SaldoStrategy implements TransactionStrategy {

    private final ReceitaStrategy receitaStrategy;
    private final DespesaStrategy despesaStrategy;

    public SaldoStrategy(ReceitaStrategy receitaStrategy,
                         DespesaStrategy despesaStrategy) {
        this.receitaStrategy = receitaStrategy;
        this.despesaStrategy = despesaStrategy;
    }

    @Override
    public BigDecimal calcular(List<Transaction> transacoes) {

        BigDecimal receitas = receitaStrategy.calcular(transacoes);

        BigDecimal despesas = despesaStrategy.calcular(transacoes);

        return receitas.subtract(despesas);
    }
}