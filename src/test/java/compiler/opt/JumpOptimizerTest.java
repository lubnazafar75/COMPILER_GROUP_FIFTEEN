
package compiler.opt;

import compiler.ir.IrInstruction;
import compiler.ir.IrOp;

import org.junit.jupiter.api.Test;

import java.util.List;

import static compiler.opt.OptTestUtil.after;
import static compiler.opt.OptTestUtil.unchangedBy;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Phase 5 tests: tidying up the jumps and labels.
 *
 * Owner: Michael Addo (0159)
 */
class JumpOptimizerTest {

    private final JumpOptimizer optimizer = new JumpOptimizer();

    @Test
    void aJumpToTheNextInstructionIsRemoved() {
        assertEquals(
                List.of("print a"),
                after(
                        optimizer,
                        IrInstruction.jump("L1"),
                        IrInstruction.label("L1"),
                        IrInstruction.print("a")
                ),
                "the jump did nothing, and then L1 had no one jumping to it"
        );
    }

    @Test
    void aJumpThatReallyGoesSomewhereStays() {
        assertTrue(
                unchangedBy(
                        optimizer,
                        IrInstruction.label("L1"),
                        IrInstruction.print("a"),
                        IrInstruction.jump("L1")
                )
        );
    }

    @Test
    void codeAfterAJumpCannotBeReached() {
        assertEquals(
                List.of(
                        "goto L1",
                        "L1:",
                        "print \"after\"",
                        "goto L1"
                ),
                after(
                        optimizer,
                        IrInstruction.jump("L1"),
                        IrInstruction.print("\"never\""),
                        IrInstruction.label("L1"),
                        IrInstruction.print("\"after\""),
                        IrInstruction.jump("L1")
                )
        );
    }

    @Test
    void codeAfterAReturnCannotBeReachedEither() {
        assertEquals(
                List.of("return"),
                after(
                        optimizer,
                        IrInstruction.returnValue(null),
                        IrInstruction.print("\"never\"")
                )
        );
    }

    @Test
    void aLabelMakesCodeReachableAgain() {
        assertEquals(
                List.of(
                        "goto L2",
                        "L2:",
                        "print \"reached\"",
                        "goto L2"
                ),
                after(
                        optimizer,
                        IrInstruction.jump("L2"),
                        IrInstruction.print("\"never\""),
                        IrInstruction.label("L2"),
                        IrInstruction.print("\"reached\""),
                        IrInstruction.jump("L2")
                )
        );
    }

    @Test
    void aLabelNobodyJumpsToIsRemoved() {
        assertEquals(
                List.of("print a"),
                after(
                        optimizer,
                        IrInstruction.label("L9"),
                        IrInstruction.print("a")
                )
        );
    }

    @Test
    void aLabelThatAConditionalJumpUsesStays() {
        assertTrue(
                unchangedBy(
                        optimizer,
                        IrInstruction.jumpIfFalse("t1", "L1"),
                        IrInstruction.print("a"),
                        IrInstruction.label("L1")
                )
        );
    }

    @Test
    void aConditionalJumpIsNeverRemovedEvenToTheNextInstruction() {
        // Control can still fall through it, so it is not a no-op.
        assertEquals(
                List.of(
                        "if_false t1 goto L1",
                        "L1:",
                        "print a",
                        "if_true t2 goto L1"
                ),
                after(
                        optimizer,
                        IrInstruction.jumpIfFalse("t1", "L1"),
                        IrInstruction.label("L1"),
                        IrInstruction.print("a"),
                        IrInstruction.jumpIfTrue("t2", "L1")
                )
        );
    }

    @Test
    void labelsBetweenAJumpAndItsTargetDoNotStopIt() {
        assertEquals(
                List.of("print a"),
                after(
                        optimizer,
                        IrInstruction.jump("L2"),
                        IrInstruction.label("L1"),
                        IrInstruction.label("L2"),
                        IrInstruction.print("a")
                )
        );
    }

    @Test
    void theElseShapePhaseThreeProducesIsTidiedUp() {
        // if (c) A else B, where the else branch turned out to be empty.
        assertEquals(
                List.of(
                        "if_false t1 goto L1",
                        "print \"then\"",
                        "L1:"
                ),
                after(
                        optimizer,
                        IrInstruction.jumpIfFalse("t1", "L1"),
                        IrInstruction.print("\"then\""),
                        IrInstruction.jump("L2"),
                        IrInstruction.label("L1"),
                        IrInstruction.label("L2")
                )
        );
    }

    @Test
    void anEmptyProgramIsLeftAlone() {
        assertTrue(unchangedBy(optimizer));
    }

    @Test
    void thePassHasAName() {
        assertEquals("Jump optimization", optimizer.name());
    }
}
