
package compiler;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class MainOptModeTest {

    private record Result(int code, String output, String error) {}

    private Result run(String mode, String source) throws IOException {
        Path file = Files.createTempFile("optimizer-test", ".mini");

        try {
            Files.writeString(file, source, StandardCharsets.UTF_8);

            ByteArrayOutputStream output = new ByteArrayOutputStream();
            ByteArrayOutputStream error = new ByteArrayOutputStream();

            int code = Main.run(
                    new String[]{mode, file.toString()},
                    new PrintStream(output),
                    new PrintStream(error),
                    new StringReader("")
            );

            return new Result(
                    code,
                    output.toString(StandardCharsets.UTF_8),
                    error.toString(StandardCharsets.UTF_8)
            );
        } finally {
            Files.deleteIfExists(file);
        }
    }

    @Test
    void optModeDisplaysBeforeAndAfterIrAndReport() throws IOException {
        Result result = run("--opt",
                "int x = 2 + 3;\nprint x;\n");

        assertEquals(Main.OK, result.code());
        assertTrue(result.output().contains("--- before ---"));
        assertTrue(result.output().contains("--- after ---"));
        assertTrue(result.output().contains("Optimization report:"));
    }

    @Test
    void optModeFoldsConstants() throws IOException {
        Result result = run("--opt",
                "int x = 2 + 3;\nprint x;\n");

        String after = result.output().split("--- after ---")[1];

        assertTrue(after.contains("5"));
        assertFalse(after.contains("2 + 3"));
    }

    @Test
    void optModeRemovesUnusedVariables() throws IOException {
        Result result = run("--opt",
                "int used = 1;\nint unused = 99;\nprint used;\n");

        String after = result.output().split("--- after ---")[1];

        assertFalse(after.contains("unused"));
        assertTrue(result.output().contains("--- before ---"));
    }

    @Test
    void optModeAcceptsAValidProgram() throws IOException {
        Result result = run("--opt",
                "int n;\ninput n;\nprint n;\n");

        assertEquals(Main.OK, result.code());
        assertTrue(result.output().contains("Optimization report:"));
    }

    @Test
    void optModeStopsOnSemanticErrors() throws IOException {
        Result result = run("--opt", "print missing;\n");

        assertEquals(Main.SEMANTIC_ERRORS, result.code());
        assertTrue(result.error().contains("semantic"));
    }

    @Test
    void optModeStopsOnSyntaxErrors() throws IOException {
        Result result = run("--opt",
                "int x = 5\nprint x;\n");

        assertEquals(Main.SYNTAX_ERRORS, result.code());
    }

    @Test
    void invalidModeReturnsUsageError() throws IOException {
        Result result = run("--invalid", "print 1;\n");

        assertEquals(Main.USAGE_ERROR, result.code());
        assertTrue(result.error().contains("--opt"));
    }

    @Test
    void missingFileReturnsIoError() {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        ByteArrayOutputStream error = new ByteArrayOutputStream();

        int code = Main.run(
                new String[]{"--opt", "missing_optimizer_test.mini"},
                new PrintStream(output),
                new PrintStream(error),
                new StringReader("")
        );

        assertEquals(Main.IO_ERROR, code);
    }
}
