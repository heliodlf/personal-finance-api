package com.heliodlf.personal_finance_api.dto;

public class AudioAiResponseDTO {

    private String transcricao;
    private String resposta;

    public AudioAiResponseDTO() {
    }

    public AudioAiResponseDTO(String transcricao, String resposta) {
        this.transcricao = transcricao;
        this.resposta = resposta;
    }

    public String getTranscricao() {
        return transcricao;
    }

    public void setTranscricao(String transcricao) {
        this.transcricao = transcricao;
    }

    public String getResposta() {
        return resposta;
    }

    public void setResposta(String resposta) {
        this.resposta = resposta;
    }
}
