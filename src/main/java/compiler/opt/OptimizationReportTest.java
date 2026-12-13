
package compiler.opt;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Phase 5 tests: the report, the operand questions, and what a pass
 * gives back.
 *
 * Owner: Egmine James (0163)
 */
class OptimizationReportTest {

    // ---- the report -----------------------------------------------------

    @Test
    void aNewReportIsEmpty() {
        OptimizationReport report = new OptimizationReport();

        assertTrue(report.isEmpty());
        assertEquals(0, report.totalChanges());
    }

    @Test
    void aPassThatDidNothingIsNotListed() {
        OptimizationReport report = new OptimizationReport();

        report.record("Constant folding", 0);
        assertTrue(report.isEmpty());
    }

    @Test
    void changesFromSeveralRoundsAreAddedUp() {
        OptimizationReport report = new OptimizationReport();

        report.record("Constant folding", 2);
        report.record("Constant folding", 3);

        assertEquals(1, report.getEntries().size(), "one line per pass, not per round");
        assertEquals(5, report.getEntries().get(0).changes());
        assertEquals(5, report.totalChanges());
    }

    @Test
    void sizesAndTheNumberRemoved() {
        OptimizationReport report = new OptimizationReport();

        report.setSizes(33, 21);

        assertEquals(33, report.instructionsBefore());
        assertEquals(21, report.instructionsAfter());
        assertEquals(12, report.removed());
        assertEquals(36, report.percentRemoved());
    }

    @Test
    void anEmptyProgramDoesNotDivideByZero() {
        OptimizationReport report = new OptimizationReport();

        report.setSizes(0, 0);
        assertEquals(0, report.percentRemoved());
    }

    @Test
    void theReportNamesEveryPassThatFired() {
        OptimizationReport report = new OptimizationReport();

        report.setSizes(10, 6);
        report.record("Constant folding", 2);
        report.record("Dead code elimination", 4);
        report.setRounds(3);

        String text = report.toString();

        assertTrue(text.contains("Instructions before : 10"));
        assertTrue(text.contains("Instructions after  : 6"));
        assertTrue(text.contains("Constant folding"));
        assertTrue(text.contains("Dead code elimination"));
        assertTrue(text.contains("Rounds"));
    }

    @Test
    void aReportWithNothingToSaySaysSo() {
        OptimizationReport report = new OptimizationReport();

        report.setSizes(4, 4);
        assertTrue(report.toString().contains("Nothing to improve."));
    }

    @Test
    void theEntryListCannotBeChangedFromOutside() {
        OptimizationReport report = new OptimizationReport();

        report.record("Constant folding", 1);

        assertThrows(UnsupportedOperationException.class, () -> report.getEntries().clear());
    }

    // ---- what a pass gives back -----------------------------------------

    @Test
    void anUnchangedResultReportsNoChanges() {
        var program = OptTestUtil.ir();

        Optimization.Result result = Optimization.Result.unchanged(program);

        assertEquals(0, result.changes());
        assertFalse(result.changedAnything());
        assertEquals(program, result.program());
    }

    @Test
    void aResultWithChangesSaysSo() {
        assertTrue(new Optimization.Result(OptTestUtil.ir(), 3).changedAnything());
    }

    // ---- the operand questions ------------------------------------------

    @Test
    void numbersAreToldFromNames() {
        assertTrue(Operands.isNumber("7"));
        assertTrue(Operands.isNumber("-3"));
        assertTrue(Operands.isNumber("2.5"));
        assertFalse(Operands.isNumber("x"));
        assertFalse(Operands.isNumber("t1"));
        assertFalse(Operands.isNumber(null));
        assertFalse(Operands.isNumber(""));
    }

    @Test
    void wholeNumbersAreToldFromFloats() {
        assertTrue(Operands.isInteger("7"));
        assertTrue(Operands.isInteger("-3"));
        assertFalse(Operands.isInteger("2.5"));
        assertFalse(Operands.isInteger("x"));
    }

    @Test
    void stringLiteralsKeepTheirQuotes() {
        assertTrue(Operands.isStringLiteral("\"hi\""));
        assertFalse(Operands.isStringLiteral("hi"));
        assertEquals("hi", Operands.textOf("\"hi\""));
        assertEquals("\"hi\"", Operands.quote("hi"));
    }

    @Test
    void namesAndTemporaries() {
        assertTrue(Operands.isName("x"));
        assertTrue(Operands.isName("t1"));
        assertFalse(Operands.isName("7"));
        assertFalse(Operands.isName("\"a\""));
        assertTrue(Operands.isTemporary("t1"));
        assertTrue(Operands.isTemporary("t27"));
        assertFalse(Operands.isTemporary("total"));
        assertFalse(Operands.isTemporary("t"));
        assertFalse(Operands.isTemporary("x1"));
    }

    @Test
    void numbersAreWrittenBackTheWayTheCompilerWritesThem() {
        assertEquals("5", Operands.number(5L));
        assertEquals("-3", Operands.number(-3L));
        assertEquals("2.5", Operands.number(2.5));
        assertEquals("2.0", Operands.number(2.0), "a whole float keeps its .0");
    }
}
