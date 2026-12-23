package com.heliodlf.personal_finance_api.service;

import com.heliodlf.personal_finance_api.dto.TransactionRequestDTO;
import com.heliodlf.personal_finance_api.exception.ResourceNotFoundException;
import com.heliodlf.personal_finance_api.mapper.TransactionMapper;
import com.heliodlf.personal_finance_api.model.Transaction;
import com.heliodlf.personal_finance_api.repository.TransactionRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
public class TransactionService {

    private final TransactionRepository repository;
    private final FinancialReportService financialReportService;

    public TransactionService(
            TransactionRepository repository,
            FinancialReportService financialReportService) {
        this.repository = repository;
        this.financialReportService = financialReportService;
    }

    public Transaction criarTransaction(Transaction transaction) {
        validarTransacao(transaction);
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

    public Transaction updateTransaction(Long id, TransactionRequestDTO dto) {

        Transaction transaction = findTransactionById(id);

        TransactionMapper.updateEntity(transaction, dto);
        validarTransacao(transaction);

        return repository.save(transaction);
    }

    public BigDecimal calcularSaldo() {
        return financialReportService.calcularSaldo();
    }

    private void validarTransacao(Transaction transaction) {
        if (transaction == null) {
            throw new IllegalArgumentException("Transação não pode ser nula");
        }
        if (transaction.getAmount() == null || transaction.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Valor deve ser maior que zero");
        }
        if (transaction.getType() == null) {
            throw new IllegalArgumentException("Tipo da transação é obrigatório");
        }
    }

}