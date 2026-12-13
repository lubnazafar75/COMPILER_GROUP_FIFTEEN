package compiler;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Phase 4 tests: the --asm and --run modes of Main.
 *
 * Owner: Mercy Atta Gyamfi (0164)
 */
class MainCodegenModeTest {

    /** What a run of Main printed and returned. */
    private static final class Result {
        int code;
        String out;
        String err;
    }

    private static Path writeTemp(String content) throws IOException {
        Path file = Files.createTempFile("group15-p4-", ".mini");
        file.toFile().deleteOnExit();
        Files.writeString(file, content, StandardCharsets.UTF_8);
        return file;
    }

    private static Result run(String input, String... args) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ByteArrayOutputStream err = new ByteArrayOutputStream();
        Result result = new Result();
        result.code = Main.run(args,
                new PrintStream(out, true, StandardCharsets.UTF_8),
                new PrintStream(err, true, StandardCharsets.UTF_8),
                new StringReader(input));
        result.out = out.toString(StandardCharsets.UTF_8);
        result.err = err.toString(StandardCharsets.UTF_8);
        return result;
    }

    @Test
    void asmModePrintsANumberedListing() throws IOException {
        Result result = run("", "--asm", writeTemp("int x = 1 + 2;\nprint x;\n").toString());
        assertEquals(Main.OK, result.code);
        assertTrue(result.out.contains("0000 PUSH 1"));
        assertTrue(result.out.contains("ADD"));
        assertTrue(result.out.contains("PRINT"));
        assertTrue(result.out.contains("HALT"));
        assertTrue(result.out.contains("machine instruction(s)."));
    }

    @Test
    void runModeRunsTheProgram() throws IOException {
        Result result = run("", "--run", writeTemp("int x = 1 + 2;\nprint x;\n").toString());
        assertEquals(Main.OK, result.code);
        assertTrue(result.out.contains("3"), "the program printed its answer");
    }

    @Test
    void runModeAcceptsAProgramThatReturnsAValue() throws IOException {
        Result result = run("", "--run",
                writeTemp("int x = 40 + 2;\nprint x;\nreturn x;\n").toString());
        assertEquals(Main.OK, result.code);
        assertTrue(result.out.contains("42"));
        assertEquals("", result.err);
    }

    @Test
    void runModeReadsInput() throws IOException {
        Result result = run("6\n", "--run",
                writeTemp("int n;\ninput n;\nprint n * 7;\n").toString());
        assertEquals(Main.OK, result.code);
        assertTrue(result.out.contains("42"));
    }

    @Test
    void aLoopRunsToCompletion() throws IOException {
        Result result = run("", "--run", writeTemp("""
                int n = 3;
                while (n > 0) {
                    print n;
                    n = n - 1;
                }
                """).toString());
        assertEquals(Main.OK, result.code);
        assertTrue(result.out.contains("3"));
        assertTrue(result.out.contains("2"));
        assertTrue(result.out.contains("1"));
    }

    @Test
    void divideByZeroIsARuntimeErrorWithExitCodeSix() throws IOException {
        Result result = run("", "--run",
                writeTemp("int x = 1;\nint y = 0;\nprint x / y;\n").toString());
        assertEquals(Main.RUNTIME_ERROR, result.code);
        assertEquals(6, Main.RUNTIME_ERROR);
        assertTrue(result.err.contains("Runtime error: divide by zero"));
    }

    @Test
    void semanticErrorsStopTheRunBeforeCodeGeneration() throws IOException {
        Result result = run("", "--run", writeTemp("print missing;\n").toString());
        assertEquals(Main.SEMANTIC_ERRORS, result.code);
        assertTrue(result.err.contains("semantic error(s) found:"));
        assertFalse(result.out.contains("HALT"), "no code is generated for a bad program");
    }

    @Test
    void syntaxErrorsStopTheRunEvenEarlier() throws IOException {
        Result result = run("", "--asm", writeTemp("int x = 5\nprint x;\n").toString());
        assertEquals(Main.SYNTAX_ERRORS, result.code);
    }

    @Test
    void theEarlierModesStillWork() throws IOException {
        Path file = writeTemp("int n = 1;\nprint n;\n");
        assertEquals(Main.OK, run("", "--tokens", file.toString()).code);
        assertEquals(Main.OK, run("", "--ast", file.toString()).code);
        assertEquals(Main.OK, run("", "--check", file.toString()).code);
        assertEquals(Main.OK, run("", "--ir", file.toString()).code);
    }

    @Test
    void anUnknownModeListsAllSixModes() throws IOException {
        Result result = run("", "--compile", writeTemp("print 1;\n").toString());
        assertEquals(Main.USAGE_ERROR, result.code);
        for (String mode : new String[] {"--tokens", "--ast", "--check", "--ir", "--asm", "--run"}) {
            assertTrue(result.err.contains(mode), "usage should mention " + mode);
        }
    }

    @Test
    void aMissingFileIsAnIoError() {
        assertEquals(Main.IO_ERROR, run("", "--run", "no/such/file.mini").code);
    }
}
