package com.heliodlf.personal_finance_api.service;

import com.heliodlf.personal_finance_api.model.TipoTransacao;
import com.heliodlf.personal_finance_api.model.Transaction;
import com.heliodlf.personal_finance_api.repository.TransactionRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TransactionServiceTest {

    @Mock
    private TransactionRepository  transactionRepository;

    @InjectMocks
    private TransactionService transactionService;

        @Test
        void deveRetornarUmTransactionQuandoIdExistir(){

            // Arrange (Preparação)
            Long id=1L;

            Transaction transaction = new Transaction();
            transaction.setId(id);
            transaction.setDescription("Salário");
            transaction.setAmount(new BigDecimal("5000.00"));
            transaction.setType(TipoTransacao.RECEITA);
            transaction.setCategory("Trabalho");
            transaction.setDate(LocalDate.now());

            when(transactionRepository.findById(id))
                    .thenReturn(Optional.of(transaction));

            // Act (Execução)
            Transaction resultado = transactionService.findTransactionById(id);

            // Assert (Verificação)
            assertEquals(id, resultado.getId());
            assertEquals("Salário", resultado.getDescription());
            assertEquals(new BigDecimal("5000.00"), resultado.getAmount());
            assertEquals(TipoTransacao.RECEITA, resultado.getType());
            assertEquals("Trabalho", resultado.getCategory());
            assertEquals(transaction.getDate(), resultado.getDate());

            verify(transactionRepository).findById(id);
        }
}
