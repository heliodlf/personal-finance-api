package com.heliodlf.personal_finance_api.service;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

@Service
public class AiService {

    private final ChatClient chatClient;
    private final FinanceTools financeTools;

    public AiService(ChatClient chatClient, FinanceTools financeTools) {
        this.chatClient = chatClient;
        this.financeTools = financeTools;
    }

    public String perguntar(String pergunta){

        return chatClient
                .prompt()
                .system("""
                                Você é o assistente financeiro desta aplicação.

                                REGRAS OBRIGATÓRIAS:

                                1. Para perguntas sobre saldo, use consultarSaldo().
                                2. Para perguntas sobre receitas, use consultarReceitas().
                                3. Para perguntas sobre despesas, use consultarDespesas().
                                4. Para registrar uma transação, use cadastrarTransacao().
                                5. Nunca invente valores financeiros.
                                6. O valor usado no cadastro deve aparecer explicitamente
                                na mensagem do usuário.
                                7. Se o valor estiver ausente, incompreensível ou ambíguo,
                                NÃO chame cadastrarTransacao().
                                8. Nesse caso, peça ao usuário para informar novamente o valor.
                                9. Nunca transforme palavras desconhecidas em valores por suposição.
                                10. Responda sempre em português do Brasil.
                                """)
                .user(pergunta)
                .tools(financeTools)
                .call()
                .content();
    }
}
