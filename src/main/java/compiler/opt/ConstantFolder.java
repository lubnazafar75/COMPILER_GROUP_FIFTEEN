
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
        IrOp op = instruction.op();

        if (op == IrOp.NEG && Operands.isNumber(instruction.left())) {
            String value = instruction.left();

            return Operands.isInteger(value)
                    ? Operands.number(-Operands.asLong(value))
                    : Operands.number(-Operands.asDouble(value));
        }

        if (!op.isBinary()) {
            return null;
        }

        String left = instruction.left();
        String right = instruction.right();

        if (op == IrOp.ADD
                && Operands.isStringLiteral(left)
                && Operands.isStringLiteral(right)) {

            return Operands.quote(
                    Operands.textOf(left) + Operands.textOf(right));
        }

        if (!Operands.isNumber(left) || !Operands.isNumber(right)) {
            return null;
        }

        return arithmetic(op, left, right);
    }

    /** Only the five arithmetic operations; comparisons produce bools. */

    private static String arithmetic(IrOp op, String left, String right) {
        boolean wholeNumbers =
                Operands.isInteger(left) && Operands.isInteger(right);

        if ((op == IrOp.DIV || op == IrOp.MOD)
                && Operands.asDouble(right) == 0) {
            return null;
        }

        if (wholeNumbers) {
            long a = Operands.asLong(left);
            long b = Operands.asLong(right);

            switch (op) {
                case ADD: return Operands.number(a + b);
                case SUB: return Operands.number(a - b);
                case MUL: return Operands.number(a * b);
                case DIV: return Operands.number(a / b);
                case MOD: return Operands.number(a % b);
                default: return null;
            }
        }

        double a = Operands.asDouble(left);
        double b = Operands.asDouble(right);

        switch (op) {
            case ADD: return Operands.number(a + b);
            case SUB: return Operands.number(a - b);
            case MUL: return Operands.number(a * b);
            case DIV: return Operands.number(a / b);
            case MOD: return Operands.number(a % b);
            default: return null;
        }
    }


}
