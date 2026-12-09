package com.enterprise.risk;

import com.enterprise.risk.ai.PythonRiskAnalyzer;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;

class PythonRiskAnalyzerTests {

    private static final Path DIR = Path.of("ai");
    private static final Path SCRIPT = DIR.resolve("predict.py");

    @Test
    void scriptWarningsOnStderrAreNotReadAsTheRiskLevel() throws Exception {
        assertThat(Files.exists(SCRIPT)).as("ai/predict.py must not exist before this test").isFalse();
        boolean createdDir = !Files.isDirectory(DIR);
        Files.createDirectories(DIR);
        try {
            Files.writeString(SCRIPT, """
                    import sys
                    print("warning: model file is old", file=sys.stderr, flush=True)
                    print("MEDIUM" if float(sys.argv[1]) > 100 else "LOW")
                    """);
            assertThat(new PythonRiskAnalyzer().analyze(new BigDecimal("250.00"))).contains("MEDIUM");
        } finally {
            Files.deleteIfExists(SCRIPT);
            if (createdDir) {
                Files.deleteIfExists(DIR);
            }
        }
    }
}
