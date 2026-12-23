package com.heliodlf.personal_finance_api.service;

import com.heliodlf.personal_finance_api.exception.AudioTranscriptionException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
public class AudioTranscriptionService {

    private final String pythonCommand;
    private final String whisperModel;
    private final long timeoutSeconds;
    private final Set<String> allowedExtensions;

    public AudioTranscriptionService(
            @Value("${whisper.python-command:py}") String pythonCommand,
            @Value("${whisper.model:base}") String whisperModel,
            @Value("${whisper.timeout-seconds:120}") long timeoutSeconds,
            @Value("${whisper.allowed-extensions:.wav,.mp3,.m4a,.ogg,.webm,.flac}") String allowedExtensions) {

        this.pythonCommand = pythonCommand;
        this.whisperModel = whisperModel;
        this.timeoutSeconds = timeoutSeconds;
        this.allowedExtensions = Arrays.stream(allowedExtensions.split(","))
                .map(String::trim)
                .map(ext -> ext.toLowerCase(Locale.ROOT))
                .filter(ext -> !ext.isEmpty())
                .collect(Collectors.toUnmodifiableSet());
    }

    public String transcrever(MultipartFile arquivo) {

        validarArquivo(arquivo);

        String extensao = extrairExtensao(arquivo.getOriginalFilename());
        Path pastaTemporaria = null;

        try {
            // Cria uma pasta temporária exclusiva para esta transcrição
            pastaTemporaria = Files.createTempDirectory("whisper-");

            // Nome fixo para sabermos exatamente qual será o .txt
            Path arquivoAudio = pastaTemporaria.resolve("entrada" + extensao);

            arquivo.transferTo(arquivoAudio.toFile());

            ProcessBuilder processBuilder = new ProcessBuilder(
                    pythonCommand,
                    "-m",
                    "whisper",
                    arquivoAudio.toAbsolutePath().toString(),
                    "--language", "Portuguese",
                    "--initial_prompt",
                    "Comandos financeiros em português do Brasil. Valores em reais, receitas, despesas, salário, alimentação, transporte. Exemplos: cinquenta reais, cem reais, quinhentos reais, mil reais.",
                    "--model", whisperModel,
                    "--output_format", "txt",
                    "--output_dir", pastaTemporaria.toAbsolutePath().toString(),
                    "--verbose", "False"
            );

            processBuilder.redirectErrorStream(true);

            Process processo = processBuilder.start();

            String saida = new String(
                    processo.getInputStream().readAllBytes(),
                    StandardCharsets.UTF_8
            );

            boolean finalizado = processo.waitFor(timeoutSeconds, TimeUnit.SECONDS);

            if (!finalizado) {
                processo.destroyForcibly();
                throw new AudioTranscriptionException(
                        "Transcrição de áudio excedeu o tempo limite de " + timeoutSeconds + " segundos."
                );
            }

            int codigoSaida = processo.exitValue();

            if (codigoSaida != 0) {
                throw new AudioTranscriptionException(
                        "Erro ao executar Whisper: " + saida
                );
            }

            Path arquivoTexto = pastaTemporaria.resolve("entrada.txt");

            if (!Files.exists(arquivoTexto)) {
                throw new AudioTranscriptionException(
                        "Arquivo de transcrição não foi gerado. Saída do Whisper: " + saida
                );
            }

            return Files.readString(
                    arquivoTexto,
                    StandardCharsets.UTF_8
            ).trim();

        } catch (InterruptedException e) {

            Thread.currentThread().interrupt();

            throw new AudioTranscriptionException(
                    "Transcrição interrompida",
                    e
            );

        } catch (IOException e) {

            throw new AudioTranscriptionException(
                    "Erro ao transcrever áudio: " + e.getMessage(),
                    e
            );

        } finally {

            limparPastaTemporaria(pastaTemporaria);
        }
    }

    private void validarArquivo(MultipartFile arquivo) {
        if (arquivo == null || arquivo.isEmpty()) {
            throw new IllegalArgumentException(
                    "Arquivo de áudio é obrigatório e não pode estar vazio."
            );
        }

        String extensao = extrairExtensao(arquivo.getOriginalFilename());

        if (!allowedExtensions.contains(extensao)) {
            throw new IllegalArgumentException(
                    "Formato de áudio não suportado (" + extensao + "). Formatos permitidos: " + allowedExtensions
            );
        }
    }

    private String extrairExtensao(String nomeOriginal) {
        if (nomeOriginal == null || !nomeOriginal.contains(".")) {
            throw new IllegalArgumentException(
                    "Nome do arquivo deve conter uma extensão válida. Formatos permitidos: " + allowedExtensions
            );
        }

        return nomeOriginal.substring(nomeOriginal.lastIndexOf(".")).toLowerCase(Locale.ROOT);
    }

    private void limparPastaTemporaria(Path pastaTemporaria) {
        if (pastaTemporaria == null) {
            return;
        }

        try (Stream<Path> paths = Files.walk(pastaTemporaria)) {
            paths.sorted(Comparator.reverseOrder())
                    .forEach(path -> {
                        try {
                            Files.deleteIfExists(path);
                        } catch (IOException ignored) {
                        }
                    });
        } catch (IOException ignored) {
        }
    }
}