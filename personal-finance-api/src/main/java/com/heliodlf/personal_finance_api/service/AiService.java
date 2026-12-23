package com.heliodlf.personal_finance_api.service;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

@Service
public class AiService {

    private final ChatClient chatClient;
    private final FinanceTools financeTools;

    public AiService(ChatClient chatClient, FinanceTools financeTools) {
        this.chatClient = chatClient;
        this.financeTools = financeTools;
    }

    public String perguntar(String pergunta) {

        String dataHoje = LocalDate.now().toString();

        return chatClient
                .prompt()
                .system("""
                        Você é o assistente financeiro desta aplicação.
                        A data de hoje é %s (formato AAAA-MM-DD). Use essa referência para expressões como "hoje" ou "ontem".

                        REGRAS OBRIGATÓRIAS:

                        1. Para perguntas sobre saldo, use consultarSaldo().
                        2. Para perguntas sobre receitas, use consultarReceitas().
                        3. Para perguntas sobre despesas, use consultarDespesas().
                        4. Para listar transações recentes, use listarTransacoes().
                        5. Para consultar transações de uma categoria, use consultarPorCategoria().
                        6. Para consultar transações em um intervalo de datas, use consultarPorPeriodo().
                        7. Para registrar uma transação, use cadastrarTransacao().
                        8. Nunca invente valores financeiros.
                        9. O valor usado no cadastro deve aparecer explicitamente na mensagem do usuário.
                        10. Se o valor estiver ausente, incompreensível ou ambíguo, NÃO chame cadastrarTransacao() e peça ao usuário para informar novamente o valor.
                        11. Nunca transforme palavras desconhecidas em valores por suposição.
                        12. Responda sempre em português do Brasil.
                        """.formatted(dataHoje))
                .user(pergunta)
                .tools(financeTools)
                .call()
                .content();
    }
}
