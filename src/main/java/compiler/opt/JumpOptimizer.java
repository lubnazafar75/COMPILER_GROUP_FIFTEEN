
package compiler.opt;

import compiler.ir.IrInstruction;
import compiler.ir.IrOp;
import compiler.ir.IrProgram;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Tidies up the control flow. Three jobs, in this order:
 *
 * 1. A jump to the instruction that comes next anyway does nothing:
 *
 *    goto L1
 *    L1: --> L1:
 *    print a print a
 *
 * 2. Code after an unconditional jump, before the next label, can never
 *    be reached:
 *
 *    goto L2
 *    print "never" --> goto L2
 *    L2: L2:
 *
 * 3. A label nothing jumps to is only a marker; it can go:
 *
 *    L9: --> (nothing)
 *
 * Phase 3's if/else and short-circuit code often leaves exactly these
 * three shapes behind, so this pass pays for itself on almost any
 * program with a condition in it.
 *
 * Owner: Michael Addo (0159)
 */
public final class JumpOptimizer implements Optimization {

    @Override
    public String name() {
        return "Jump optimization";
    }

    @Override
    public Result apply(IrProgram program) {
        List<IrInstruction> work =
                new ArrayList<>(program.instructions());

        int changes = 0;

        changes += removeJumpsToTheNextInstruction(work);
        changes += removeUnreachableCode(work);
        changes += removeUnusedLabels(work);

        return changes == 0
                ? Result.unchanged(program)
                : new Result(new IrProgram(work), changes);
    }

    /** Job 1: drop a jump whose target is the next real instruction. */
    private static int removeJumpsToTheNextInstruction(
            List<IrInstruction> work) {

        int changes = 0;

        for (int i = work.size() - 1; i >= 0; i--) {
            IrInstruction instruction = work.get(i);

            if (instruction.op() != IrOp.JUMP) {
                continue;
            }

            if (fallsStraightInto(work, i, instruction.left())) {
                work.remove(i);
                changes++;
            }
        }

        return changes;
    }

    /**
     * True if only labels sit between this instruction and the target label.
     */
    private static boolean fallsStraightInto(
            List<IrInstruction> work,
            int from,
            String label) {

        for (int i = from + 1; i < work.size(); i++) {
            IrInstruction next = work.get(i);

            if (next.op() != IrOp.LABEL) {
                return false;
            }

            if (next.result().equals(label)) {
                return true;
            }
        }

        return false;
    }

    /**
     * Job 2: drop everything between an unconditional jump and the next label.
     */
    private static int removeUnreachableCode(List<IrInstruction> work) {
        int changes = 0;
        boolean reachable = true;

        for (int i = 0; i < work.size(); i++) {
            IrOp op = work.get(i).op();

            if (op == IrOp.LABEL) {
                reachable = true;
                continue;
            }

            if (!reachable) {
                work.remove(i);
                i--;
                changes++;
                continue;
            }

            if (op == IrOp.JUMP || op == IrOp.RETURN) {
                reachable = false;
            }
        }

        return changes;
    }

    /** Job 3: drop a label that no jump mentions. */
    private static int removeUnusedLabels(List<IrInstruction> work) {
        Set<String> targets = new HashSet<>();

        for (IrInstruction instruction : work) {
            switch (instruction.op()) {

                case JUMP:
                    targets.add(instruction.left());
                    break;

                case JUMP_IF_FALSE:
                case JUMP_IF_TRUE:
                    targets.add(instruction.right());
                    break;

                default:
                    break;
            }
        }

        int changes = 0;

        for (int i = work.size() - 1; i >= 0; i--) {
            IrInstruction instruction = work.get(i);

            if (instruction.op() == IrOp.LABEL
                    && !targets.contains(instruction.result())) {

                work.remove(i);
                changes++;
            }
        }

        return changes;
    }
}
