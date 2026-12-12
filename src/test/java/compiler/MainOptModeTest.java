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
 * Phase 5 tests: the --opt mode of Main.
 *
 * Owner: Mercy Atta Gyamfi (0164)
 */
class MainOptModeTest {

    /** What a run of Main printed and returned. */
    private static final class Result {
        int code;
        String out;
        String err;
    }

    private static Path writeTemp(String content) throws IOException {
        Path file = Files.createTempFile("group15-p5-", ".mini");
        file.toFile().deleteOnExit();
        Files.writeString(file, content, StandardCharsets.UTF_8);
        return file;
    }

    private static Result run(String... args) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ByteArrayOutputStream err = new ByteArrayOutputStream();
        Result result = new Result();
        result.code = Main.run(args,
                new PrintStream(out, true, StandardCharsets.UTF_8),
                new PrintStream(err, true, StandardCharsets.UTF_8),
                new StringReader(""));
        result.out = out.toString(StandardCharsets.UTF_8);
        result.err = err.toString(StandardCharsets.UTF_8);
        return result;
    }

    @Test
    void optModeShowsTheProgramBeforeAndAfter() throws IOException {
        Result result = run("--opt", writeTemp("int x = 2 + 3;\nprint x;\n").toString());
        assertEquals(Main.OK, result.code);
        assertTrue(result.out.contains("--- before ---"));
        assertTrue(result.out.contains("--- after ---"));
        assertTrue(result.out.contains("Optimization report"));
    }

    @Test
    void constantsAreFoldedBeforeTheyReachTheMachine() throws IOException {
        Result result = run("--opt", writeTemp("int x = 2 + 3;\nprint x;\n").toString());
        String after = result.out.substring(result.out.indexOf("--- after ---"));
        assertTrue(after.contains("5"), "2 + 3 was worked out at compile time");
        assertFalse(after.contains("2 + 3"), "the addition is gone");
        assertFalse(after.contains("+"), "no arithmetic is left to do at run time");
    }

    @Test
    void theReportCountsTheInstructions() throws IOException {
        Result result = run("--opt", writeTemp("int x = 2 + 3;\nprint x;\n").toString());
        assertTrue(result.out.contains("Instructions before :"));
        assertTrue(result.out.contains("Instructions after  :"));
        assertTrue(result.out.contains("Removed"));
    }

    @Test
    void anUnusedVariableIsRemoved() throws IOException {
        Result result = run("--opt",
                writeTemp("int used = 1;\nint unused = 99;\nprint used;\n").toString());
        String after = result.out.substring(result.out.indexOf("--- after ---"));
        assertFalse(after.contains("unused"), "nothing ever reads it");
    }

    @Test
    void aProgramWithNothingToImproveSaysSo() throws IOException {
        Result result = run("--opt", writeTemp("int n;\ninput n;\nprint n;\n").toString());
        assertEquals(Main.OK, result.code);
        assertTrue(result.out.contains("Optimization report"));
    }

    @Test
    void semanticErrorsStopTheRunBeforeOptimizing() throws IOException {
        Result result = run("--opt", writeTemp("print missing;\n").toString());
        assertEquals(Main.SEMANTIC_ERRORS, result.code);
        assertFalse(result.out.contains("--- before ---"));
    }

    @Test
    void syntaxErrorsStopTheRunEvenEarlier() throws IOException {
        Result result = run("--opt", writeTemp("int x = 5\nprint x;\n").toString());
        assertEquals(Main.SYNTAX_ERRORS, result.code);
    }

    @Test
    void theOtherModesStillWork() throws IOException {
        Path file = writeTemp("int n = 1;\nprint n;\n");
        assertEquals(Main.OK, run("--tokens", file.toString()).code);
        assertEquals(Main.OK, run("--ast", file.toString()).code);
        assertEquals(Main.OK, run("--check", file.toString()).code);
        assertEquals(Main.OK, run("--ir", file.toString()).code);
        assertEquals(Main.OK, run("--asm", file.toString()).code);
        assertEquals(Main.OK, run("--run", file.toString()).code);
    }

    @Test
    void theUsageMessageListsOpt() throws IOException {
        Result result = run("--optimise", writeTemp("print 1;\n").toString());
        assertEquals(Main.USAGE_ERROR, result.code);
        assertTrue(result.err.contains("--opt"));
    }

    @Test
    void aMissingFileIsStillAnIoError() {
        assertEquals(Main.IO_ERROR, run("--opt", "no/such/file.mini").code);
    }
}
