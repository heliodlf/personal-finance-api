package com.heliodlf.personal_finance_api.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AudioTranscriptionServiceTest {

    private AudioTranscriptionService service;

    @BeforeEach
    void setUp() {
        service = new AudioTranscriptionService("py", "base", 30L, ".wav,.mp3,.m4a,.ogg");
    }

    @Test
    void deveRejeitarArquivoNuloOuVazio() {
        MockMultipartFile vazio = new MockMultipartFile(
                "arquivo", "comando.wav", "audio/wav", new byte[0]
        );

        assertThrows(IllegalArgumentException.class, () -> service.transcrever(null));
        assertThrows(IllegalArgumentException.class, () -> service.transcrever(vazio));
    }

    @Test
    void deveRejeitarArquivoSemExtensaoOuFormatoNaoSuportado() {
        MockMultipartFile semExtensao = new MockMultipartFile(
                "arquivo", "comando", "audio/wav", new byte[]{1, 2, 3}
        );
        MockMultipartFile txt = new MockMultipartFile(
                "arquivo", "comando.txt", "text/plain", "ola".getBytes()
        );

        assertThrows(IllegalArgumentException.class, () -> service.transcrever(semExtensao));

        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> service.transcrever(txt)
        );
        assertTrue(ex.getMessage().contains(".txt"));
    }
}
