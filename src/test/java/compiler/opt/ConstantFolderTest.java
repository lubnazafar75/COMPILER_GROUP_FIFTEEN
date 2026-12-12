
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
 * Phase 5 tests: working out at compile time anything already known.
 *
 */
class ConstantFolderTest {

    private final ConstantFolder folder = new ConstantFolder();

    @Test
    void theFiveArithmeticOperationsOnWholeNumbers() {
        assertEquals(List.of("t1 = 5"),
                after(folder, IrInstruction.binary(IrOp.ADD, "t1", "2", "3")));

        assertEquals(List.of("t1 = 1"),
                after(folder, IrInstruction.binary(IrOp.SUB, "t1", "4", "3")));

        assertEquals(List.of("t1 = 12"),
                after(folder, IrInstruction.binary(IrOp.MUL, "t1", "4", "3")));

        assertEquals(List.of("t1 = 2"),
                after(folder, IrInstruction.binary(IrOp.DIV, "t1", "7", "3")));

        assertEquals(List.of("t1 = 1"),
                after(folder, IrInstruction.binary(IrOp.MOD, "t1", "7", "3")));
    }

    @Test
    void wholeNumberDivisionThrowsTheRemainderAway() {
        assertEquals(List.of("t1 = 2"),
                after(folder, IrInstruction.binary(IrOp.DIV, "t1", "8", "4")));

        assertEquals(List.of("t1 = 3"),
                after(folder, IrInstruction.binary(IrOp.DIV, "t1", "10", "3")));
    }

    @Test
    void anyFloatMakesTheAnswerAFloat() {
        assertEquals(List.of("t1 = 5.5"),
                after(folder, IrInstruction.binary(IrOp.ADD, "t1", "2", "3.5")));

        assertEquals(List.of("t1 = 7.0"),
                after(folder, IrInstruction.binary(IrOp.MUL, "t1", "3.5", "2")));
    }

    @Test
    void negatingAConstant() {
        assertEquals(List.of("t1 = -4"),
                after(folder, IrInstruction.unary(IrOp.NEG, "t1", "4")));

        assertEquals(List.of("t1 = -1.5"),
                after(folder, IrInstruction.unary(IrOp.NEG, "t1", "1.5")));
    }

    @Test
    void twoStringsAreJoined() {
        assertEquals(List.of("t1 = \"ab\""),
                after(folder,
                        IrInstruction.binary(IrOp.ADD, "t1", "\"a\"", "\"b\"")));
    }

    @Test
    void aNameIsNotAConstantSoNothingIsFolded() {
        assertTrue(unchangedBy(folder,
                IrInstruction.binary(IrOp.ADD, "t1", "a", "3")));

        assertTrue(unchangedBy(folder,
                IrInstruction.binary(IrOp.ADD, "t1", "2", "b")));

        assertTrue(unchangedBy(folder,
                IrInstruction.unary(IrOp.NEG, "t1", "x")));
    }

    @Test
    void divisionByZeroIsLeftToFailAtRunTime() {
        assertTrue(unchangedBy(folder,
                        IrInstruction.binary(IrOp.DIV, "t1", "1", "0")),
                "the program is supposed to fail when it runs, not when it compiles");

        assertTrue(unchangedBy(folder,
                IrInstruction.binary(IrOp.MOD, "t1", "1", "0")));
    }

    @Test
    void comparisonsAreNotFoldedBecauseTheAnswerIsABool() {
        assertTrue(unchangedBy(folder,
                IrInstruction.binary(IrOp.LT, "t1", "1", "2")));

        assertTrue(unchangedBy(folder,
                IrInstruction.binary(IrOp.EQ, "t1", "1", "1")));

        assertTrue(unchangedBy(folder,
                IrInstruction.unary(IrOp.NOT, "t1", "x")));
    }

    @Test
    void mixingAStringAndANumberIsNotFolded() {
        assertTrue(unchangedBy(folder,
                IrInstruction.binary(IrOp.ADD, "t1", "\"a\"", "2")));
    }
}
