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
 * Phase 5 tests: using the original name instead of a copy of it.
 *
 * Owner: Kessina Alex (0160)
 */
class CopyPropagatorTest {

    private final CopyPropagator propagator = new CopyPropagator();

    @Test
    void aLaterUseOfTheCopyBecomesTheOriginal() {
        assertEquals(List.of("t2 = t1", "print t1"),
                after(propagator,
                        IrInstruction.copy("t2", "t1"),
                        IrInstruction.print("t2")));
    }

    @Test
    void bothOperandsAreReplaced() {
        assertEquals(List.of("a = x", "b = y", "t1 = x + y"),
                after(propagator,
                        IrInstruction.copy("a", "x"),
                        IrInstruction.copy("b", "y"),
                        IrInstruction.binary(IrOp.ADD, "t1", "a", "b")));
    }

    @Test
    void theCopyItselfIsLeftForDeadCodeEliminationToRemove() {
        List<String> result = after(propagator,
                IrInstruction.copy("t2", "t1"),
                IrInstruction.print("t2"));
        assertTrue(result.contains("t2 = t1"), "each pass does one job");
    }

    @Test
    void aCopyOfAConstantIsPropagatedToo() {
        // This is where most of the gain is: the constant reaches the places
        // that use it, and constant folding can then finish the job.
        assertEquals(List.of("x = 5", "print 5"),
                after(propagator,
                        IrInstruction.copy("x", "5"),
                        IrInstruction.print("x")));
    }

    @Test
    void aChainOfCopiesFollowsBackOneStepPerRound() {
        assertEquals(List.of("b = a", "c = a", "print a"),
                after(propagator,
                        IrInstruction.copy("b", "a"),
                        IrInstruction.copy("c", "b"),
                        IrInstruction.print("c")));
    }

    @Test
    void writingToTheCopyEndsIt() {
        assertEquals(List.of("t2 = t1", "t2 = 9", "print 9"),
                after(propagator,
                        IrInstruction.copy("t2", "t1"),
                        IrInstruction.copy("t2", "9"),
                        IrInstruction.print("t2")),
                "t2 holds 9 now, not whatever t1 holds");
    }

    @Test
    void writingToTheOriginalEndsItToo() {
        assertEquals(List.of("t2 = t1", "t1 = 9", "print t2"),
                after(propagator,
                        IrInstruction.copy("t2", "t1"),
                        IrInstruction.copy("t1", "9"),
                        IrInstruction.print("t2")),
                "t1 has moved on, so t2 is no longer the same value");
    }

    @Test
    void inputEndsTheCopyAsWell() {
        assertEquals(List.of("t2 = t1", "input t1", "print t2"),
                after(propagator,
                        IrInstruction.copy("t2", "t1"),
                        IrInstruction.input("t1"),
                        IrInstruction.print("t2")));
    }

    @Test
    void aCopyIsNotCarriedAcrossALabel() {
        assertEquals(List.of("t2 = t1", "L1:", "print t2"),
                after(propagator,
                        IrInstruction.copy("t2", "t1"),
                        IrInstruction.label("L1"),
                        IrInstruction.print("t2")),
                "a jump may land on L1 with t1 and t2 holding anything");
    }

    @Test
    void aCopyIsNotCarriedPastAJumpEither() {
        assertEquals(List.of("t2 = t1", "goto L1", "print t2"),
                after(propagator,
                        IrInstruction.copy("t2", "t1"),
                        IrInstruction.jump("L1"),
                        IrInstruction.print("t2")));
    }

    @Test
    void itWorksInsideEachBlockSeparately() {
        assertEquals(List.of("a = x", "print x", "L1:", "b = y", "print y"),
                after(propagator,
                        IrInstruction.copy("a", "x"),
                        IrInstruction.print("a"),
                        IrInstruction.label("L1"),
                        IrInstruction.copy("b", "y"),
                        IrInstruction.print("b")));
    }

    @Test
    void theConditionOfAJumpIsReplacedToo() {
        assertEquals(List.of("t2 = t1", "if_false t1 goto L1"),
                after(propagator,
                        IrInstruction.copy("t2", "t1"),
                        IrInstruction.jumpIfFalse("t2", "L1")));
    }

    @Test
    void aLabelNameIsNeverMistakenForASlot() {
        assertTrue(unchangedBy(propagator,
                IrInstruction.label("L1"),
                IrInstruction.jump("L1")));
    }

    @Test
    void thePassHasAName() {
        assertEquals("Copy propagation", propagator.name());
    }
}
