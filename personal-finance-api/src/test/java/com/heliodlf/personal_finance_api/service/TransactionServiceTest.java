package com.heliodlf.personal_finance_api.service;

import com.heliodlf.personal_finance_api.dto.TransactionRequestDTO;
import com.heliodlf.personal_finance_api.exception.ResourceNotFoundException;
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
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TransactionServiceTest {

    @Mock
    private TransactionRepository transactionRepository;

    @Mock
    private FinancialReportService financialReportService;

    @InjectMocks
    private TransactionService transactionService;

    private Transaction criarTransacaoExemplo(Long id) {
        Transaction transaction = new Transaction();
        transaction.setId(id);
        transaction.setDescription("Salário");
        transaction.setAmount(new BigDecimal("5000.00"));
        transaction.setType(TipoTransacao.RECEITA);
        transaction.setCategory("Trabalho");
        transaction.setDate(LocalDate.of(2026, 1, 10));
        return transaction;
    }

    @Test
    void deveRetornarUmTransactionQuandoIdExistir() {
        Long id = 1L;
        Transaction transaction = criarTransacaoExemplo(id);

        when(transactionRepository.findById(id)).thenReturn(Optional.of(transaction));

        Transaction resultado = transactionService.findTransactionById(id);

        assertEquals(id, resultado.getId());
        assertEquals("Salário", resultado.getDescription());
        assertEquals(new BigDecimal("5000.00"), resultado.getAmount());
        assertEquals(TipoTransacao.RECEITA, resultado.getType());
        assertEquals("Trabalho", resultado.getCategory());
        assertEquals(transaction.getDate(), resultado.getDate());
        verify(transactionRepository).findById(id);
    }

    @Test
    void deveLancarResourceNotFoundExceptionQuandoIdNaoExistir() {
        when(transactionRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> transactionService.findTransactionById(99L)
        );
    }

    @Test
    void deveCriarTransacaoValida() {
        Transaction transaction = criarTransacaoExemplo(null);
        Transaction salva = criarTransacaoExemplo(1L);
        when(transactionRepository.save(transaction)).thenReturn(salva);

        Transaction resultado = transactionService.criarTransaction(transaction);

        assertEquals(1L, resultado.getId());
        verify(transactionRepository).save(transaction);
    }

    @Test
    void deveRejeitarTransacaoComValorNaoPositivoOuTipoNulo() {
        Transaction zero = criarTransacaoExemplo(null);
        zero.setAmount(BigDecimal.ZERO);

        Transaction negativa = criarTransacaoExemplo(null);
        negativa.setAmount(new BigDecimal("-10.00"));

        Transaction semTipo = criarTransacaoExemplo(null);
        semTipo.setType(null);

        assertThrows(IllegalArgumentException.class, () -> transactionService.criarTransaction(null));
        assertThrows(IllegalArgumentException.class, () -> transactionService.criarTransaction(zero));
        assertThrows(IllegalArgumentException.class, () -> transactionService.criarTransaction(negativa));
        assertThrows(IllegalArgumentException.class, () -> transactionService.criarTransaction(semTipo));
        verify(transactionRepository, never()).save(any());
    }

    @Test
    void deveListarTodasTransacoes() {
        List<Transaction> lista = List.of(criarTransacaoExemplo(1L));
        when(transactionRepository.findAll()).thenReturn(lista);

        List<Transaction> resultado = transactionService.listarTransactions();

        assertEquals(1, resultado.size());
        verify(transactionRepository).findAll();
    }

    @Test
    void deveAtualizarTransacaoExistente() {
        Transaction existente = criarTransacaoExemplo(1L);
        TransactionRequestDTO dto = new TransactionRequestDTO();
        dto.setDescription("Mercado");
        dto.setAmount(new BigDecimal("350.00"));
        dto.setType(TipoTransacao.DESPESA);
        dto.setCategory("Alimentação");
        dto.setDate(LocalDate.of(2026, 2, 1));

        when(transactionRepository.findById(1L)).thenReturn(Optional.of(existente));
        when(transactionRepository.save(existente)).thenReturn(existente);

        Transaction atualizada = transactionService.updateTransaction(1L, dto);

        assertEquals("Mercado", atualizada.getDescription());
        assertEquals(new BigDecimal("350.00"), atualizada.getAmount());
        assertEquals(TipoTransacao.DESPESA, atualizada.getType());
        assertEquals("Alimentação", atualizada.getCategory());
        assertEquals(LocalDate.of(2026, 2, 1), atualizada.getDate());
        verify(transactionRepository).save(existente);
    }

    @Test
    void deveDeletarTransacaoExistente() {
        Transaction existente = criarTransacaoExemplo(1L);
        when(transactionRepository.findById(1L)).thenReturn(Optional.of(existente));

        transactionService.deleteTransactionById(1L);

        verify(transactionRepository).delete(existente);
    }

    @Test
    void deveDelegarCalculoDeSaldoParaFinancialReportService() {
        when(financialReportService.calcularSaldo()).thenReturn(new BigDecimal("1250.00"));

        BigDecimal saldo = transactionService.calcularSaldo();

        assertEquals(new BigDecimal("1250.00"), saldo);
        verify(financialReportService).calcularSaldo();
    }
}
