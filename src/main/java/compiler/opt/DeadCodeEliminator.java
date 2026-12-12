package compiler.opt;

import compiler.ir.IrInstruction;
import compiler.ir.IrOp;
import compiler.ir.IrProgram;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Removes instructions that work something out and then throw it away.
 *
 *     t1 = a + b
 *     t2 = t1            <-- nothing ever reads t2
 *     print t1
 *
 * After copy propagation this happens a lot: the copy is left behind with
 * no one reading it, and this pass sweeps it up.
 *
 * The rule is deliberately careful. An instruction goes only if:
 *
 *   - it writes to a name (so prints, inputs, returns and jumps all stay,
 *     because they do something you can see); and
 *   - that name is never read ANYWHERE in the program.
 *
 * "Anywhere", not "later", because a loop can jump backwards: an
 * instruction near the end may well be read by one near the start.
 *
 *     L1:
 *       print n          <-- reads n
 *       n = n - 1        <-- writes n, and the read above comes AFTER it
 *       goto L1              in the program but BEFORE it in time
 *
 * Owner: Osei Yeboah (0158)
 */
public final class DeadCodeEliminator implements Optimization {

    @Override
    public String name() {
        return "Dead code elimination";
    }

    @Override
    public Result apply(IrProgram program) {
        Set<String> read = namesRead(program);
        List<IrInstruction> out = new ArrayList<>();
        int changes = 0;

        for (IrInstruction instruction : program.instructions()) {
            if (isDead(instruction, read)) {
                changes++;
            } else {
                out.add(instruction);
            }
        }
        return changes == 0 ? Result.unchanged(program)
                : new Result(new IrProgram(out), changes);
    }

    /** True if this instruction's only effect is to set a name nobody reads. */
    public static boolean isDead(IrInstruction instruction, Set<String> namesRead) {
        String written = writtenName(instruction);
        return written != null && !namesRead.contains(written);
    }

    /** Every name used as an operand anywhere in the program. */
    public static Set<String> namesRead(IrProgram program) {
        Set<String> read = new HashSet<>();
        for (IrInstruction instruction : program.instructions()) {
            IrOp op = instruction.op();
            if (op == IrOp.LABEL || op == IrOp.JUMP) {
                continue; // their operands are label names, not slots
            }
            addIfName(read, instruction.left());
            if (op != IrOp.JUMP_IF_FALSE && op != IrOp.JUMP_IF_TRUE) {
                addIfName(read, instruction.right());
            }
        }
        return read;
    }

    /**
     * The slot this instruction writes to, or null. INPUT writes a slot
     * but is never dead: it also consumes a line of the program's input,
     * which is something you can observe.
     */
    private static String writtenName(IrInstruction instruction) {
        IrOp op = instruction.op();
        if (op.isBinary() || op.isUnary() || op == IrOp.COPY) {
            return instruction.result();
        }
        return null;
    }

    private static void addIfName(Set<String> read, String operand) {
        if (Operands.isName(operand)) {
            read.add(operand);
        }
    }
}
