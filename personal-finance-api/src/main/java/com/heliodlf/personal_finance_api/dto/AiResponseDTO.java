package com.heliodlf.personal_finance_api.dto;

public class AiResponseDTO {

    private String resposta;

    public AiResponseDTO() {
    }

    public AiResponseDTO(String resposta) {
        this.resposta = resposta;
    }

    public String getResposta() {
        return resposta;
    }

    public void setResposta(String resposta) {
        this.resposta = resposta;
    }
}
