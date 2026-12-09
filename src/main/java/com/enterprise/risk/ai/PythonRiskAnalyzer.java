package com.enterprise.risk.ai;

import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

/**
 * Optional hook for an external scoring script at ai/predict.py (not included in this repository).
 * The script gets the amount as its only argument and prints a risk level on its first line.
 */
@Component
public class PythonRiskAnalyzer {

    private static final Path SCRIPT = Path.of("ai", "predict.py");
    private static final long TIMEOUT_SECONDS = 5;

    /** The script's risk level, or empty when the script is missing, fails, prints nothing or times out. */
    public Optional<String> analyze(BigDecimal amount) {
        if (!Files.isRegularFile(SCRIPT)) {
            return Optional.empty();
        }
        Process process = null;
        try {
            process = new ProcessBuilder("python3", SCRIPT.toString(), amount.toPlainString())
                    // Warnings on stderr must not be read as the risk level.
                    .redirectError(ProcessBuilder.Redirect.DISCARD)
                    .start();
            if (!process.waitFor(TIMEOUT_SECONDS, TimeUnit.SECONDS) || process.exitValue() != 0) {
                return Optional.empty();
            }
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(process.getInputStream(), StandardCharsets.UTF_8))) {
                String line = reader.readLine();
                return line == null || line.isBlank() ? Optional.empty() : Optional.of(line.trim());
            }
        } catch (IOException e) {
            return Optional.empty();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return Optional.empty();
        } finally {
            if (process != null && process.isAlive()) {
                process.destroyForcibly();
            }
        }
    }
}
