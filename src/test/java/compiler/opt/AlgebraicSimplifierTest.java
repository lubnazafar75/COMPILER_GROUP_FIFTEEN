package compiler.opt;

import compiler.ir.IrInstruction;
import compiler.ir.IrOp;
import org.junit.jupiter.api.Test;

import java.util.List;

import static compiler.opt.OptTestUtil.after;
import static compiler.opt.OptTestUtil.changes;
import static compiler.opt.OptTestUtil.unchangedBy;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Phase 5 tests: the rules of arithmetic, applied to expressions whose
 * value is not known yet.
 *
 * Owner: Oliver Sedinam Agbenyadzi (0170)
 */
class AlgebraicSimplifierTest {

    private final AlgebraicSimplifier simplifier = new AlgebraicSimplifier();

    @Test
    void addingZeroChangesNothing() {
        assertEquals(List.of("t1 = x"), after(simplifier, IrInstruction.binary(IrOp.ADD, "t1", "x", "0")));
        assertEquals(List.of("t1 = x"), after(simplifier, IrInstruction.binary(IrOp.ADD, "t1", "0", "x")));
    }

    @Test
    void subtractingZeroChangesNothing() {
        assertEquals(List.of("t1 = x"), after(simplifier, IrInstruction.binary(IrOp.SUB, "t1", "x", "0")));
    }

    @Test
    void zeroMinusSomethingIsNotSimplified() {
        assertTrue(unchangedBy(simplifier, IrInstruction.binary(IrOp.SUB, "t1", "0", "x")),
                "0 - x is -x, which is not a copy");
    }

    @Test
    void multiplyingByOneChangesNothing() {
        assertEquals(List.of("t1 = x"), after(simplifier, IrInstruction.binary(IrOp.MUL, "t1", "x", "1")));
        assertEquals(List.of("t1 = x"), after(simplifier, IrInstruction.binary(IrOp.MUL, "t1", "1", "x")));
    }

    @Test
    void dividingByOneChangesNothing() {
        assertEquals(List.of("t1 = x"), after(simplifier, IrInstruction.binary(IrOp.DIV, "t1", "x", "1")));
    }

    @Test
    void oneDividedBySomethingIsNotSimplified() {
        assertTrue(unchangedBy(simplifier, IrInstruction.binary(IrOp.DIV, "t1", "1", "x")));
    }

    @Test
    void multiplyingByZeroGivesZero() {
        assertEquals(List.of("t1 = 0"), after(simplifier, IrInstruction.binary(IrOp.MUL, "t1", "x", "0")));
        assertEquals(List.of("t1 = 0"), after(simplifier, IrInstruction.binary(IrOp.MUL, "t1", "0", "x")));
    }

    @Test
    void itWorksOnNamesNotJustConstants() {
        // Constant folding cannot touch this one: the value of total is unknown.
        assertEquals(List.of("sum = total"),
                after(simplifier, IrInstruction.binary(IrOp.ADD, "sum", "total", "0")));
    }

    @Test
    void floatZeroAndOneAreLeftAlone() {
        assertTrue(unchangedBy(simplifier, IrInstruction.binary(IrOp.ADD, "t1", "x", "0.0")),
                "an int and a float give a float, so the type would change");
        assertTrue(unchangedBy(simplifier, IrInstruction.binary(IrOp.MUL, "t1", "x", "1.0")));
    }

    @Test
    void aStringPlusEmptyIsLeftAlone() {
        assertTrue(unchangedBy(simplifier,
                IrInstruction.binary(IrOp.ADD, "t1", "\"\"", "x")));
    }

    @Test
    void operationsWithNoRuleAreLeftAlone() {
        assertTrue(unchangedBy(simplifier, IrInstruction.binary(IrOp.MOD, "t1", "x", "1")));
        assertTrue(unchangedBy(simplifier, IrInstruction.binary(IrOp.LT, "t1", "x", "0")));
        assertTrue(unchangedBy(simplifier, IrInstruction.binary(IrOp.ADD, "t1", "x", "2")));
        assertTrue(unchangedBy(simplifier, IrInstruction.print("x")));
    }

    @Test
    void eachSimplificationCountsAsOneChange() {
        assertEquals(2, changes(simplifier,
                IrInstruction.binary(IrOp.ADD, "t1", "a", "0"),
                IrInstruction.binary(IrOp.MUL, "t2", "b", "1"),
                IrInstruction.print("t2")));
    }

    @Test
    void simplifyCanBeAskedAboutOneInstruction() {
        assertEquals("x",
                AlgebraicSimplifier.simplify(IrInstruction.binary(IrOp.ADD, "t1", "x", "0")).left());
        assertNull(AlgebraicSimplifier.simplify(IrInstruction.binary(IrOp.ADD, "t1", "x", "2")));
    }

    @Test
    void thePassHasAName() {
        assertEquals("Algebraic simplification", simplifier.name());
    }
}
