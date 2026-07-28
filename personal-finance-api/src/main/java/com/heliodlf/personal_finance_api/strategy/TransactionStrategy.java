package com.heliodlf.personal_finance_api.strategy;

import com.heliodlf.personal_finance_api.model.Transaction;

import java.math.BigDecimal;
import java.util.List;

public interface TransactionStrategy {

    BigDecimal calcular(List<Transaction> transacoes);

}
