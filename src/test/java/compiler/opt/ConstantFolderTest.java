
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
}
