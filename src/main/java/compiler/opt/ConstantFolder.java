
package compiler.opt;

import compiler.ir.IrInstruction;
import compiler.ir.IrOp;
import compiler.ir.IrProgram;

import java.util.ArrayList;
import java.util.List;

/**
 * Works out, at compile time, anything whose answer is already known.
 *
 *     t1 = 2 + 3          becomes      t1 = 5
 *     t2 = -4                          t2 = -4
 *     t3 = "a" + "b"                   t3 = "ab"
 *
 * The folded instruction becomes a COPY, which later passes can often
 * remove altogether.
 *
 * What is deliberately NOT folded:
 *
 *   - division or remainder by zero;
 *   - comparisons and !;
 *   - anything with a name in it.
 *
 */
public final class ConstantFolder implements Optimization {

    @Override
    public String name() {
        return "Constant folding";
    }

    @Override
    public Result apply(IrProgram program) {
        List<IrInstruction> out = new ArrayList<>();
        int changes = 0;

        for (IrInstruction instruction : program.instructions()) {
            String folded = fold(instruction);

            if (folded == null) {
                out.add(instruction);
            } else {
                out.add(IrInstruction.copy(instruction.result(), folded));
                changes++;
            }
        }

        return changes == 0 ? Result.unchanged(program)
                : new Result(new IrProgram(out), changes);
    }

    /**
     * The constant this instruction always produces, or null if it cannot
     * be worked out at compile time.
     */
    public static String fold(IrInstruction instruction) {
        return null;
    }
}
