package compiler.opt;

import compiler.ir.IrInstruction;
import compiler.ir.IrOp;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static compiler.opt.OptTestUtil.after;
import static compiler.opt.OptTestUtil.changes;
import static compiler.opt.OptTestUtil.ir;
import static compiler.opt.OptTestUtil.unchangedBy;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Phase 5 tests: removing work whose answer nobody reads.
 *
 * Owner: Osei Yeboah (0158)
 */
class DeadCodeEliminatorTest {

    private final DeadCodeEliminator eliminator = new DeadCodeEliminator();

    @Test
    void aValueNobodyReadsIsRemoved() {
        assertEquals(List.of("print a"),
                after(eliminator,
                        IrInstruction.binary(IrOp.ADD, "t1", "1", "2"),
                        IrInstruction.print("a")));
    }

    @Test
    void aValueThatIsReadStays() {
        assertTrue(unchangedBy(eliminator,
                IrInstruction.binary(IrOp.ADD, "t1", "1", "2"),
                IrInstruction.print("t1")));
    }

    @Test
    void anUnreadCopyIsRemoved() {
        assertEquals(List.of("print t1"),
                after(eliminator,
                        IrInstruction.copy("t2", "t1"),
                        IrInstruction.print("t1")));
    }

    @Test
    void anUnreadUnaryIsRemoved() {
        assertEquals(List.of("print a"),
                after(eliminator,
                        IrInstruction.unary(IrOp.NEG, "t1", "5"),
                        IrInstruction.print("a")));
    }

    @Test
    void thingsYouCanSeeAreNeverRemoved() {
        assertTrue(unchangedBy(eliminator, IrInstruction.print("\"hello\"")));
        assertTrue(unchangedBy(eliminator, IrInstruction.returnValue(null)));
        assertTrue(unchangedBy(eliminator, IrInstruction.label("L1"), IrInstruction.jump("L1")));
    }

    @Test
    void inputStaysEvenWhenNobodyReadsIt() {
        assertTrue(unchangedBy(eliminator, IrInstruction.input("n")),
                "it consumes a line of input, which is something you can observe");
    }

    @Test
    void aVariableReadOnlyByABackwardJumpStays() {
        // n is written at the bottom of the loop and read at the top. If the
        // pass only looked FORWARD it would wrongly delete the write.
        assertTrue(unchangedBy(eliminator,
                IrInstruction.label("L1"),
                IrInstruction.print("n"),
                IrInstruction.binary(IrOp.SUB, "t1", "n", "1"),
                IrInstruction.copy("n", "t1"),
                IrInstruction.jump("L1")));
    }

    @Test
    void aConditionReadByAJumpCounts() {
        assertTrue(unchangedBy(eliminator,
                IrInstruction.binary(IrOp.GT, "t1", "a", "0"),
                IrInstruction.jumpIfFalse("t1", "L1"),
                IrInstruction.label("L1")));
    }

    @Test
    void aLabelNameIsNotASlotThatCountsAsARead() {
        assertEquals(List.of("L1:", "goto L1"),
                after(eliminator,
                        IrInstruction.copy("L1", "x"),
                        IrInstruction.label("L1"),
                        IrInstruction.jump("L1")),
                "the jump reads a LABEL called L1, not a variable called L1");
    }

    @Test
    void severalDeadInstructionsGoInOnePass() {
        assertEquals(3, changes(eliminator,
                IrInstruction.binary(IrOp.ADD, "t1", "1", "2"),
                IrInstruction.binary(IrOp.MUL, "t2", "3", "4"),
                IrInstruction.copy("t3", "9"),
                IrInstruction.print("a")));
    }

    @Test
    void namesReadListsEveryOperandThatIsAName() {
        Set<String> read = DeadCodeEliminator.namesRead(ir(
                IrInstruction.binary(IrOp.ADD, "t1", "a", "5"),
                IrInstruction.print("b")));
        assertTrue(read.contains("a"));
        assertTrue(read.contains("b"));
        assertFalse(read.contains("5"), "a constant is not a name");
        assertFalse(read.contains("t1"), "t1 is written here, not read");
    }

    @Test
    void isDeadCanBeAskedAboutOneInstruction() {
        assertTrue(DeadCodeEliminator.isDead(
                IrInstruction.copy("t1", "a"), Set.of("b")));
        assertFalse(DeadCodeEliminator.isDead(
                IrInstruction.copy("t1", "a"), Set.of("t1")));
        assertFalse(DeadCodeEliminator.isDead(
                IrInstruction.print("a"), Set.of()));
    }

    @Test
    void thePassHasAName() {
        assertEquals("Dead code elimination", eliminator.name());
    }
}
