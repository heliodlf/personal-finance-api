package com.heliodlf.personal_finance_api.controller;

import com.heliodlf.personal_finance_api.exception.AudioTranscriptionException;
import com.heliodlf.personal_finance_api.exception.GlobalExceptionHandler;
import com.heliodlf.personal_finance_api.service.AiService;
import com.heliodlf.personal_finance_api.service.AudioTranscriptionService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class AiControllerTest {

    @Mock
    private AiService aiService;

    @Mock
    private AudioTranscriptionService audioTranscriptionService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .standaloneSetup(new AiController(aiService, audioTranscriptionService))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void deveResponderPerguntaPorTextoEmJson() throws Exception {
        when(aiService.perguntar("Qual é meu saldo?")).thenReturn("Seu saldo atual é R$ 1.000,00.");

        mockMvc.perform(post("/ia")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "pergunta": "Qual é meu saldo?" }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.resposta").value("Seu saldo atual é R$ 1.000,00."));
    }

    @Test
    void deveRetornar400QuandoPerguntaForVazia() throws Exception {
        mockMvc.perform(post("/ia")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "pergunta": "   " }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.pergunta").exists());
    }

    @Test
    void deveTranscreverEResponderAudioEmJson() throws Exception {
        MockMultipartFile arquivo = new MockMultipartFile(
                "arquivo", "voz.wav", "audio/wav", new byte[]{1, 2, 3}
        );
        when(audioTranscriptionService.transcrever(arquivo)).thenReturn("Qual é meu saldo?");
        when(aiService.perguntar("Qual é meu saldo?")).thenReturn("Seu saldo é R$ 500,00.");

        mockMvc.perform(multipart("/ia/audio").file(arquivo))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.transcricao").value("Qual é meu saldo?"))
                .andExpect(jsonPath("$.resposta").value("Seu saldo é R$ 500,00."));
    }

    @Test
    void deveRetornar400QuandoTranscricaoForVazia() throws Exception {
        MockMultipartFile arquivo = new MockMultipartFile(
                "arquivo", "silencio.wav", "audio/wav", new byte[]{1, 2, 3}
        );
        when(audioTranscriptionService.transcrever(arquivo)).thenReturn("   ");

        mockMvc.perform(multipart("/ia/audio").file(arquivo))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erro").exists());
    }

    @Test
    void deveRetornar502QuandoWhisperFalhar() throws Exception {
        MockMultipartFile arquivo = new MockMultipartFile(
                "arquivo", "voz.wav", "audio/wav", new byte[]{1, 2, 3}
        );
        when(audioTranscriptionService.transcrever(arquivo))
                .thenThrow(new AudioTranscriptionException("Erro ao executar Whisper"));

        mockMvc.perform(multipart("/ia/audio").file(arquivo))
                .andExpect(status().isBadGateway())
                .andExpect(jsonPath("$.erro").value("Erro ao executar Whisper"));
    }
}
