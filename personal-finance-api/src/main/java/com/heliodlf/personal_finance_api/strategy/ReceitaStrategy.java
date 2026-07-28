package com.heliodlf.personal_finance_api.strategy;

import com.heliodlf.personal_finance_api.model.TipoTransacao;
import com.heliodlf.personal_finance_api.model.Transaction;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

@Component
public class ReceitaStrategy implements TransactionStrategy {

    @Override
    public BigDecimal calcular(List<Transaction> transacoes) {

        return transacoes.stream()

                .filter(t -> t.getType() == TipoTransacao.RECEITA)

                .map(Transaction::getAmount)

                .reduce(BigDecimal.ZERO, BigDecimal::add);

    }

}