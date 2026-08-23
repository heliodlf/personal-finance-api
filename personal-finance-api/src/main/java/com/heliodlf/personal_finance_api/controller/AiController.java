package com.heliodlf.personal_finance_api.controller;

import com.heliodlf.personal_finance_api.service.AiService;
import com.heliodlf.personal_finance_api.service.AudioTranscriptionService;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/ia")
public class AiController {

    private final AiService aiService;
    private final AudioTranscriptionService audioTranscriptionService;

    public AiController(
            AiService aiService,
            AudioTranscriptionService audioTranscriptionService) {

        this.aiService = aiService;
        this.audioTranscriptionService = audioTranscriptionService;
    }

    @GetMapping
    public String perguntar(@RequestParam String pergunta) {
        return aiService.perguntar(pergunta);
    }

    @PostMapping(
            value = "/audio",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public String perguntarPorAudio(
            @RequestParam("arquivo") MultipartFile arquivo) {

        String texto = audioTranscriptionService.transcrever(arquivo);
        String resposta = aiService.perguntar(texto);

        return "Transcrição: " + texto + "\n\nResposta: " + resposta;
    }
}