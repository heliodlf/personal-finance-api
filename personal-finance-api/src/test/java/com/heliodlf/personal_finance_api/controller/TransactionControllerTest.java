package com.heliodlf.personal_finance_api.controller;

import com.heliodlf.personal_finance_api.exception.GlobalExceptionHandler;
import com.heliodlf.personal_finance_api.exception.ResourceNotFoundException;
import com.heliodlf.personal_finance_api.model.TipoTransacao;
import com.heliodlf.personal_finance_api.model.Transaction;
import com.heliodlf.personal_finance_api.service.TransactionService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class TransactionControllerTest {

    @Mock
    private TransactionService transactionService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .standaloneSetup(new TransactionController(transactionService))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    private Transaction criarTransacao(Long id) {
        Transaction t = new Transaction();
        t.setId(id);
        t.setDescription("Salário");
        t.setAmount(new BigDecimal("4500.00"));
        t.setType(TipoTransacao.RECEITA);
        t.setCategory("Trabalho");
        t.setDate(LocalDate.of(2026, 3, 1));
        return t;
    }

    @Test
    void deveCriarTransacaoRetornando201() throws Exception {
        when(transactionService.criarTransaction(any(Transaction.class)))
                .thenReturn(criarTransacao(1L));

        String json = """
                {
                  "description": "Salário",
                  "amount": 4500.00,
                  "type": "RECEITA",
                  "category": "Trabalho",
                  "date": "2026-03-01"
                }
                """;

        mockMvc.perform(post("/transacoes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.description").value("Salário"))
                .andExpect(jsonPath("$.amount").value(4500.00));
    }

    @Test
    void deveRetornar400ComErrosDeValidacaoQuandoValorNegativoOuCamposVazios() throws Exception {
        String jsonInvalido = """
                {
                  "description": "",
                  "amount": -50.00,
                  "type": "DESPESA",
                  "category": "",
                  "date": "2026-03-01"
                }
                """;

        mockMvc.perform(post("/transacoes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonInvalido))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.description").exists())
                .andExpect(jsonPath("$.amount").exists())
                .andExpect(jsonPath("$.category").exists());
    }

    @Test
    void deveRetornar400QuandoJsonOuEnumInvalido() throws Exception {
        String jsonMalformado = """
                {
                  "description": "Teste",
                  "amount": 10.00,
                  "type": "INVALIDO",
                  "category": "Geral",
                  "date": "2026-03-01"
                }
                """;

        mockMvc.perform(post("/transacoes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMalformado))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erro").exists());
    }

    @Test
    void deveRetornar404QuandoTransacaoNaoExistir() throws Exception {
        when(transactionService.findTransactionById(99L))
                .thenThrow(new ResourceNotFoundException("Transação não encontrada com id: 99"));

        mockMvc.perform(get("/transacoes/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.erro").value("Transação não encontrada com id: 99"));
    }

    @Test
    void deveListarERetornarSaldoEDeletar() throws Exception {
        when(transactionService.listarTransactions()).thenReturn(List.of(criarTransacao(1L)));
        when(transactionService.calcularSaldo()).thenReturn(new BigDecimal("4500.00"));

        mockMvc.perform(get("/transacoes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1));

        mockMvc.perform(get("/transacoes/saldo"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.saldo").value(4500.00));

        mockMvc.perform(delete("/transacoes/1"))
                .andExpect(status().isNoContent());

        verify(transactionService).deleteTransactionById(1L);
    }
}
