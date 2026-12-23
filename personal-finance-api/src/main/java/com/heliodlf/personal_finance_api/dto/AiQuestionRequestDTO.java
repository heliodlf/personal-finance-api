package com.heliodlf.personal_finance_api.dto;

import jakarta.validation.constraints.NotBlank;

public class AiQuestionRequestDTO {

    @NotBlank(message = "Pergunta é obrigatória")
    private String pergunta;

    public AiQuestionRequestDTO() {
    }

    public AiQuestionRequestDTO(String pergunta) {
        this.pergunta = pergunta;
    }

    public String getPergunta() {
        return pergunta;
    }

    public void setPergunta(String pergunta) {
        this.pergunta = pergunta;
    }
}
