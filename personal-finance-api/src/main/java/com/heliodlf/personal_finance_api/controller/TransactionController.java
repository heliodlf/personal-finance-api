package com.heliodlf.personal_finance_api.controller;

import com.heliodlf.personal_finance_api.dto.SaldoResponseDTO;
import com.heliodlf.personal_finance_api.dto.TransactionResponseDTO;
import com.heliodlf.personal_finance_api.dto.TransactionRequestDTO;
import com.heliodlf.personal_finance_api.service.TransactionService;
import com.heliodlf.personal_finance_api.mapper.TransactionMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.heliodlf.personal_finance_api.model.Transaction;

import java.math.BigDecimal;
import java.util.List;
@CrossOrigin(origins="*")
@Tag(
        name = "Transações",
        description = "Gerenciamento das transações financeiras"
)
@RestController
@RequestMapping("/transacoes")

public class TransactionController {

    private final TransactionService transactionService;
    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }
    @GetMapping
    @Operation(summary = "Lista todas as transações")
    public List<TransactionResponseDTO> listar(){

        List<Transaction> transactions = transactionService.listarTransactions();

        return TransactionMapper.toResponseList(transactions);
    }

    @GetMapping("/saldo")
    @Operation(summary = "Calcula o saldo atual")
    public ResponseEntity<SaldoResponseDTO> saldo(){

        BigDecimal saldo = transactionService.calcularSaldo();

        return ResponseEntity.ok(
                new SaldoResponseDTO(saldo));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Busca uma transação pelo ID")
    public TransactionResponseDTO findTransactionById(@PathVariable("id") Long id){

        Transaction transaction = transactionService.findTransactionById(id);

        return TransactionMapper.toResponse(transaction);
    }

    @PostMapping
    @Operation(summary = "Cria uma nova transação")
    public ResponseEntity<TransactionResponseDTO> criar(
            @Valid @RequestBody TransactionRequestDTO dto) {

        Transaction transaction = TransactionMapper.toEntity(dto);

        Transaction salva = transactionService.criarTransaction(transaction);

        return ResponseEntity
                .status(201)
                .body(TransactionMapper.toResponse(salva));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualiza uma transação existente")
    public TransactionResponseDTO atualizar(
            @PathVariable Long id,
            @Valid @RequestBody TransactionRequestDTO dto){

        Transaction atualizada = transactionService.updateTransaction(id, dto);

        return TransactionMapper.toResponse(atualizada);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Remove uma transação")

    public ResponseEntity<Void> deletar(@PathVariable Long id){

        transactionService.deleteTransactionById(id);

        return ResponseEntity.noContent().build();
    }

}