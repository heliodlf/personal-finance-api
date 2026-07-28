package com.heliodlf.personal_finance_api.service;

import java.math.BigDecimal;
import com.heliodlf.personal_finance_api.exception.ResourceNotFoundException;
import com.heliodlf.personal_finance_api.model.TipoTransacao;
import com.heliodlf.personal_finance_api.model.Transaction;
import com.heliodlf.personal_finance_api.repository.TransactionRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TransactionService {

    private final TransactionRepository repository;

    public TransactionService(TransactionRepository repository) {
        this.repository = repository;
    }

    public Transaction criarTransaction(Transaction transaction) {
        return repository.save(transaction);
    }

    public List<Transaction> listarTransactions() {
        return repository.findAll();
    }

    public Transaction findTransactionById(Long id) {

        return repository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Transação não encontrada com id: " + id
                        )
                );
    }

    public void deleteTransactionById(Long id) {

        repository.deleteById(id);
    }

    public Transaction updateTransaction(Long id, Transaction newTransaction) {

        Transaction oldTransaction = findTransactionById(id);

        oldTransaction.setDescription(newTransaction.getDescription());
        oldTransaction.setAmount(newTransaction.getAmount());
        oldTransaction.setType(newTransaction.getType());
        oldTransaction.setCategory(newTransaction.getCategory());
        oldTransaction.setDate(newTransaction.getDate());

        return repository.save(oldTransaction);

    }

    public BigDecimal calcularSaldo() {

        List<Transaction> transactions = repository.findAll();

        BigDecimal saldo = BigDecimal.ZERO;

        for (Transaction transaction : transactions) {

            if (transaction.getType() == TipoTransacao.RECEITA) {

                saldo = saldo.add(transaction.getAmount());

            } else {

                saldo = saldo.subtract(transaction.getAmount());

            }

        }

        return saldo;
    }

}