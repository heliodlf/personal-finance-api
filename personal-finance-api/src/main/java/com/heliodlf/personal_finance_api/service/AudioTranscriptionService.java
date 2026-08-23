package com.heliodlf.personal_finance_api.service;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

@Service
public class AudioTranscriptionService {

    public String transcrever(MultipartFile arquivo) {

        Path pastaTemporaria = null;

        try {
            // Cria uma pasta temporária exclusiva para esta transcrição
            pastaTemporaria = Files.createTempDirectory("whisper-");

            String nomeOriginal = arquivo.getOriginalFilename();
            String extensao = ".wav";

            if (nomeOriginal != null && nomeOriginal.contains(".")) {
                extensao = nomeOriginal.substring(nomeOriginal.lastIndexOf("."));
            }

            // Nome fixo para sabermos exatamente qual será o .txt
            Path arquivoAudio = pastaTemporaria.resolve("entrada" + extensao);

            arquivo.transferTo(arquivoAudio.toFile());

            ProcessBuilder processBuilder = new ProcessBuilder(
                    "py",
                    "-m",
                    "whisper",
                    arquivoAudio.toAbsolutePath().toString(),
                    "--language", "Portuguese",
                    "--initial_prompt",
                    "Comandos financeiros em português do Brasil. Valores em reais, receitas, despesas, salário, alimentação, transporte. Exemplos: cinquenta reais, cem reais, quinhentos reais, mil reais.",
                    "--model", "base",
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

            int codigoSaida = processo.waitFor();

            if (codigoSaida != 0) {
                throw new RuntimeException(
                        "Erro ao executar Whisper: " + saida
                );
            }

            Path arquivoTexto = pastaTemporaria.resolve("entrada.txt");

            if (!Files.exists(arquivoTexto)) {
                throw new RuntimeException(
                        "Arquivo de transcrição não foi gerado. Saída do Whisper: "
                                + saida
                );
            }

            return Files.readString(
                    arquivoTexto,
                    StandardCharsets.UTF_8
            ).trim();

        } catch (InterruptedException e) {

            Thread.currentThread().interrupt();

            throw new RuntimeException(
                    "Transcrição interrompida",
                    e
            );

        } catch (IOException e) {

            throw new RuntimeException(
                    "Erro ao transcrever áudio: " + e.getMessage(),
                    e
            );

        } finally {

            if (pastaTemporaria != null) {
                try {
                    Files.walk(pastaTemporaria)
                            .sorted((a, b) -> b.compareTo(a))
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
    }
}