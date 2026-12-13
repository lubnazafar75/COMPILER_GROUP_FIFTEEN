package compiler.opt;

import compiler.ir.IrInstruction;
import compiler.ir.IrOp;
import compiler.ir.IrProgram;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Splits a program into BASIC BLOCKS: runs of instructions that always
 * execute together, from start to finish, with no way in except at the
 * top and no way out except at the bottom.
 *
 * This matters because some optimizations are only safe INSIDE a block.
 * Copy propagation is the clearest example:
 *
 *     t1 = a + 1
 *     x  = t1          <-- here x and t1 certainly hold the same value
 *   L1:                <-- but a jump can land here from anywhere,
 *     print x              so nothing above can be assumed any more
 *
 * A new block starts:
 *   - at the first instruction;
 *   - at every label, because a jump may land there;
 *   - straight after a jump or a return, because what follows is only
 *     reached some other way.
 *
 * Owner: Wrightner Owusu Ansah (0161)
 */
public final class BasicBlocks {

    /** A run of instructions: indices start (inclusive) to end (exclusive). */
    public record Block(int start, int end) {

        public int size() {
            return end - start;
        }

        public boolean contains(int index) {
            return index >= start && index < end;
        }
    }

    private BasicBlocks() { }

    /** The blocks of a program, in order. An empty program has none. */
    public static List<Block> of(IrProgram program) {
        List<IrInstruction> instructions = program.instructions();
        if (instructions.isEmpty()) {
            return List.of();
        }

        List<Integer> starts = new ArrayList<>();
        starts.add(0);
        for (int i = 0; i < instructions.size(); i++) {
            IrOp op = instructions.get(i).op();
            if (op == IrOp.LABEL && i != 0) {
                starts.add(i);
            }
            if (endsABlock(op) && i + 1 < instructions.size()) {
                starts.add(i + 1);
            }
        }

        List<Block> blocks = new ArrayList<>();
        int previous = -1;
        for (int start : starts) {
            if (start == previous) {
                continue; // a label straight after a jump starts one block, not two
            }
            previous = start;
            blocks.add(new Block(start, 0));
        }
        // Fill in each block's end: the next block's start, or the end.
        List<Block> finished = new ArrayList<>();
        for (int i = 0; i < blocks.size(); i++) {
            int start = blocks.get(i).start();
            int end = (i + 1 < blocks.size()) ? blocks.get(i + 1).start() : instructions.size();
            finished.add(new Block(start, end));
        }
        return Collections.unmodifiableList(finished);
    }

    /** True for the instructions after which control may not simply continue. */
    public static boolean endsABlock(IrOp op) {
        return op == IrOp.JUMP
                || op == IrOp.JUMP_IF_FALSE
                || op == IrOp.JUMP_IF_TRUE
                || op == IrOp.RETURN;
    }

    /** How many blocks a program has. */
    public static int count(IrProgram program) {
        return of(program).size();
    }
}
