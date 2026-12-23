package com.heliodlf.personal_finance_api.controller;

import com.heliodlf.personal_finance_api.dto.AiQuestionRequestDTO;
import com.heliodlf.personal_finance_api.dto.AiResponseDTO;
import com.heliodlf.personal_finance_api.dto.AudioAiResponseDTO;
import com.heliodlf.personal_finance_api.service.AiService;
import com.heliodlf.personal_finance_api.service.AudioTranscriptionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@Tag(
        name = "Assistente de IA",
        description = "Consultas e comandos financeiros em linguagem natural por texto ou áudio"
)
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

    @PostMapping
    @Operation(summary = "Envia uma pergunta ou comando financeiro por texto ao assistente de IA")
    public ResponseEntity<AiResponseDTO> perguntar(
            @Valid @RequestBody AiQuestionRequestDTO request) {

        String resposta = aiService.perguntar(request.getPergunta());
        return ResponseEntity.ok(new AiResponseDTO(resposta));
    }

    @PostMapping(
            value = "/audio",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    @Operation(summary = "Envia um comando de voz (áudio), transcreve via Whisper e processa com o assistente de IA")
    public ResponseEntity<AudioAiResponseDTO> perguntarPorAudio(
            @RequestParam("arquivo") MultipartFile arquivo) {

        String texto = audioTranscriptionService.transcrever(arquivo);

        if (texto.isBlank()) {
            throw new IllegalArgumentException(
                    "Não foi possível identificar fala no áudio enviado."
            );
        }

        String resposta = aiService.perguntar(texto);

        return ResponseEntity.ok(new AudioAiResponseDTO(texto, resposta));
    }
}