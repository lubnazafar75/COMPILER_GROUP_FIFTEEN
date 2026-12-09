package compiler.opt;

import compiler.ir.IrInstruction;
import compiler.ir.IrOp;
import compiler.ir.IrProgram;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * When one name has simply been copied into another, later instructions
 * can use the original and skip the middleman.
 *
 *     t1 = a + b          t1 = a + b
 *     t2 = t1        -->  t2 = t1
 *     x  = t2 * 2         x  = t1 * 2      <-- t2 replaced by t1
 *
 * A constant counts as a copy too, which is where most of the gain is:
 *
 *     t1 = 6              t1 = 6
 *     base = t1      -->  base = 6
 *     x = base * 2        x = 6 * 2        <-- constant folding then finishes the job
 *
 * The copy itself is left behind. Dead code elimination removes it on the
 * next round, once nothing reads t2 any more. Each pass does one job.
 *
 * This only runs INSIDE a basic block. Across a label the copy cannot be
 * trusted, because a jump may land there with the names holding anything:
 *
 *     t2 = t1
 *   L1:
 *     print t2        <-- control may have arrived from somewhere else
 *
 * A mapping is dropped as soon as either name is written to again.
 *
 * Owner: Kessina Alex (0160)
 */
public final class CopyPropagator implements Optimization {

    @Override
    public String name() {
        return "Copy propagation";
    }

    @Override
    public Result apply(IrProgram program) {
        List<IrInstruction> out = new ArrayList<>(program.instructions());
        int changes = 0;

        for (BasicBlocks.Block block : BasicBlocks.of(program)) {
            // name -> what it was copied from, valid only within this block
            Map<String, String> copies = new HashMap<>();

            for (int i = block.start(); i < block.end(); i++) {
                IrInstruction instruction = out.get(i);

                // A jump's label is not a slot, so it is never replaced.
                IrOp op = instruction.op();
                String left = (op == IrOp.JUMP)
                        ? instruction.left()
                        : replace(copies, instruction.left());
                String right = (op == IrOp.JUMP_IF_FALSE || op == IrOp.JUMP_IF_TRUE)
                        ? instruction.right()
                        : replace(copies, instruction.right());
                if (!same(left, instruction.left()) || !same(right, instruction.right())) {
                    instruction = new IrInstruction(
                            instruction.op(), instruction.result(), left, right);
                    out.set(i, instruction);
                    changes++;
                }

                String written = writtenName(instruction);
                if (written != null) {
                    forget(copies, written);
                    if (instruction.op() == IrOp.COPY) {
                        copies.put(written, instruction.left());
                    }
                }
            }
        }
        return changes == 0 ? Result.unchanged(program)
                : new Result(new IrProgram(out), changes);
    }

    /** The original this operand was copied from, or the operand itself. */
    private static String replace(Map<String, String> copies, String operand) {
        if (operand == null) {
            return null;
        }
        String source = copies.get(operand);
        return source == null ? operand : source;
    }

    /**
     * The name this instruction writes to, or null if it writes to none.
     * A label's "result" is its own name, not a slot, so it is excluded.
     */
    public static String writtenName(IrInstruction instruction) {
        IrOp op = instruction.op();
        if (op == IrOp.LABEL || op == IrOp.JUMP
                || op == IrOp.JUMP_IF_FALSE || op == IrOp.JUMP_IF_TRUE
                || op == IrOp.PRINT || op == IrOp.RETURN) {
            return null;
        }
        return instruction.result();
    }

    /** Drops every mapping that mentions a name that has just been written. */
    private static void forget(Map<String, String> copies, String written) {
        copies.remove(written);
        copies.values().removeIf(source -> source.equals(written));
    }

    private static boolean same(String a, String b) {
        return a == null ? b == null : a.equals(b);
    }
}
