package com.heliodlf.personal_finance_api.service;

import java.math.BigDecimal;

import com.heliodlf.personal_finance_api.dto.TransactionRequestDTO;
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

        Transaction transaction = findTransactionById(id);

        repository.delete(transaction);
    }

    public Transaction updateTransaction(Long id, TransactionRequestDTO dto){

        Transaction transaction = findTransactionById(id);

        transaction.setDescription(dto.getDescription());
        transaction.setAmount(dto.getAmount());
        transaction.setType(dto.getType());
        transaction.setCategory(dto.getCategory());
        transaction.setDate(dto.getDate());

        return  repository.save(transaction);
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