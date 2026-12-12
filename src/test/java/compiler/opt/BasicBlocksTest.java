package compiler.opt;

import compiler.ir.IrInstruction;
import compiler.ir.IrOp;
import org.junit.jupiter.api.Test;

import java.util.List;

import static compiler.opt.OptTestUtil.ir;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Phase 5 tests: splitting a program into runs that always execute
 * together.
 *
 * Owner: Wrightner Owusu Ansah (0161)
 */
class BasicBlocksTest {

    @Test
    void anEmptyProgramHasNoBlocks() {
        assertEquals(List.of(), BasicBlocks.of(ir()));
        assertEquals(0, BasicBlocks.count(ir()));
    }

    @Test
    void straightLineCodeIsOneBlock() {
        assertEquals(1, BasicBlocks.count(ir(
                IrInstruction.copy("a", "1"),
                IrInstruction.copy("b", "2"),
                IrInstruction.print("a"))));
    }

    @Test
    void aBlockKnowsItsRange() {
        BasicBlocks.Block block = BasicBlocks.of(ir(
                IrInstruction.copy("a", "1"),
                IrInstruction.print("a"))).get(0);
        assertEquals(0, block.start());
        assertEquals(2, block.end());
        assertEquals(2, block.size());
        assertTrue(block.contains(0));
        assertTrue(block.contains(1));
        assertFalse(block.contains(2));
    }

    @Test
    void aLabelStartsANewBlock() {
        List<BasicBlocks.Block> blocks = BasicBlocks.of(ir(
                IrInstruction.print("a"),
                IrInstruction.label("L1"),
                IrInstruction.print("b")));
        assertEquals(2, blocks.size());
        assertEquals(0, blocks.get(0).start());
        assertEquals(1, blocks.get(1).start());
    }

    @Test
    void aLabelAtTheVeryStartDoesNotMakeAnEmptyBlock() {
        assertEquals(1, BasicBlocks.count(ir(
                IrInstruction.label("L1"),
                IrInstruction.print("a"))));
    }

    @Test
    void aJumpEndsABlock() {
        List<BasicBlocks.Block> blocks = BasicBlocks.of(ir(
                IrInstruction.print("a"),
                IrInstruction.jump("L1"),
                IrInstruction.print("b")));
        assertEquals(2, blocks.size());
        assertEquals(2, blocks.get(0).size(), "the jump belongs to the block it ends");
    }

    @Test
    void aConditionalJumpEndsABlockToo() {
        assertEquals(2, BasicBlocks.count(ir(
                IrInstruction.jumpIfFalse("t1", "L1"),
                IrInstruction.print("a"))));
    }

    @Test
    void aReturnEndsABlock() {
        assertEquals(2, BasicBlocks.count(ir(
                IrInstruction.returnValue("x"),
                IrInstruction.print("a"))));
    }

    @Test
    void aLabelStraightAfterAJumpStartsOneBlockNotTwo() {
        assertEquals(2, BasicBlocks.count(ir(
                IrInstruction.jump("L1"),
                IrInstruction.label("L1"),
                IrInstruction.print("a"))));
    }

    @Test
    void theBlocksCoverEveryInstructionExactlyOnce() {
        var program = ir(
                IrInstruction.copy("n", "3"),
                IrInstruction.label("L1"),
                IrInstruction.binary(IrOp.GT, "t1", "n", "0"),
                IrInstruction.jumpIfFalse("t1", "L2"),
                IrInstruction.print("n"),
                IrInstruction.jump("L1"),
                IrInstruction.label("L2"));
        List<BasicBlocks.Block> blocks = BasicBlocks.of(program);

        int covered = 0;
        int expectedStart = 0;
        for (BasicBlocks.Block block : blocks) {
            assertEquals(expectedStart, block.start(), "blocks must not overlap or leave gaps");
            expectedStart = block.end();
            covered += block.size();
        }
        assertEquals(program.size(), covered);
        assertEquals(program.size(), expectedStart);
    }

    @Test
    void aTypicalLoopSplitsIntoFourBlocks() {
        assertEquals(4, BasicBlocks.count(ir(
                IrInstruction.copy("n", "3"),
                IrInstruction.label("L1"),
                IrInstruction.binary(IrOp.GT, "t1", "n", "0"),
                IrInstruction.jumpIfFalse("t1", "L2"),
                IrInstruction.print("n"),
                IrInstruction.jump("L1"),
                IrInstruction.label("L2"))));
    }

    @Test
    void theInstructionsThatEndABlock() {
        assertTrue(BasicBlocks.endsABlock(IrOp.JUMP));
        assertTrue(BasicBlocks.endsABlock(IrOp.JUMP_IF_FALSE));
        assertTrue(BasicBlocks.endsABlock(IrOp.JUMP_IF_TRUE));
        assertTrue(BasicBlocks.endsABlock(IrOp.RETURN));
        assertFalse(BasicBlocks.endsABlock(IrOp.ADD));
        assertFalse(BasicBlocks.endsABlock(IrOp.PRINT));
        assertFalse(BasicBlocks.endsABlock(IrOp.LABEL));
    }
}
