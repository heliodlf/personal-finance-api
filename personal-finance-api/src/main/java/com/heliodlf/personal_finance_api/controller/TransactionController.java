package com.heliodlf.personal_finance_api.controller;

import com.heliodlf.personal_finance_api.service.TransactionService;
import org.springframework.web.bind.annotation.*;
import com.heliodlf.personal_finance_api.model.Transaction;

import java.math.BigDecimal;
import java.util.List;
@CrossOrigin(origins="*")
@RestController
@RequestMapping("/transacoes")

public class TransactionController {

    private final TransactionService transactionService;
    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }
    @GetMapping
    public List<Transaction> listar() {

        return transactionService.listarTransactions();
    }

    @GetMapping("/saldo")
    public BigDecimal saldo() {

        return transactionService.calcularSaldo();
    }

    @GetMapping("/{id}")
    public Transaction findTransactionById(@PathVariable Long id) {

        return transactionService.findTransactionById(id);
    }

    @PostMapping
    public Transaction criar(@RequestBody Transaction transaction) {

        return transactionService.criarTransaction(transaction);
    }

    @PutMapping("/{id}")
    public Transaction atualizar(@PathVariable Long id, @RequestBody Transaction transaction) {

        return transactionService.updateTransaction(id, transaction);
    }

    @DeleteMapping("/{id}")

    public void deletar(@PathVariable Long id) {

        transactionService.deleteTransactionById(id);
    }

}