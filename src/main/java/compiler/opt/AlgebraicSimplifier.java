package compiler.opt;

import compiler.ir.IrInstruction;
import compiler.ir.IrOp;
import compiler.ir.IrProgram;

import java.util.ArrayList;
import java.util.List;

/**
 * Uses the rules of arithmetic to remove work that cannot change the
 * answer, even when the value is not known yet.
 *
 *     t1 = x + 0      becomes      t1 = x
 *     t1 = 0 + x                   t1 = x
 *     t1 = x - 0                   t1 = x
 *     t1 = x * 1                   t1 = x
 *     t1 = 1 * x                   t1 = x
 *     t1 = x / 1                   t1 = x
 *     t1 = x * 0                   t1 = 0
 *     t1 = 0 * x                   t1 = 0
 *
 * Constant folding cannot do any of these, because x is still unknown.
 * That is the point of the pass: it works on the SHAPE of the expression
 * rather than on its value.
 *
 * Only whole-number 0 and 1 count. 0.0 and 1.0 are left alone, because
 * mixing an int with a float changes the result's type, and the type was
 * settled back in Phase 3.
 *
 * Owner: Oliver Sedinam Agbenyadzi (0170)
 */
public final class AlgebraicSimplifier implements Optimization {

    @Override
    public String name() {
        return "Algebraic simplification";
    }

    @Override
    public Result apply(IrProgram program) {
        List<IrInstruction> out = new ArrayList<>();
        int changes = 0;

        for (IrInstruction instruction : program.instructions()) {
            IrInstruction simpler = simplify(instruction);
            out.add(simpler == null ? instruction : simpler);
            if (simpler != null) {
                changes++;
            }
        }
        return changes == 0 ? Result.unchanged(program)
                : new Result(new IrProgram(out), changes);
    }

    /**
     * The simpler instruction, or null if there is no rule for this one.
     * The replacement is always a COPY, because every rule here says
     * "the answer is just this operand" or "the answer is just zero".
     */
    public static IrInstruction simplify(IrInstruction instruction) {
        IrOp op = instruction.op();
        if (!op.isBinary()) {
            return null;
        }
        String result = instruction.result();
        String left = instruction.left();
        String right = instruction.right();

        boolean leftZero = isWhole(left, 0);
        boolean rightZero = isWhole(right, 0);
        boolean leftOne = isWhole(left, 1);
        boolean rightOne = isWhole(right, 1);

        switch (op) {
            case ADD:
                // Strings also use +, and "" + x is NOT x in general, so
                // only act when the other side is a number or a name.
                if (rightZero && !Operands.isStringLiteral(left)) {
                    return IrInstruction.copy(result, left);
                }
                if (leftZero && !Operands.isStringLiteral(right)) {
                    return IrInstruction.copy(result, right);
                }
                return null;

            case SUB:
                return rightZero ? IrInstruction.copy(result, left) : null;

            case MUL:
                if (rightOne) {
                    return IrInstruction.copy(result, left);
                }
                if (leftOne) {
                    return IrInstruction.copy(result, right);
                }
                if ((rightZero && Operands.isName(left)) || (leftZero && Operands.isName(right))) {
                    return IrInstruction.copy(result, "0");
                }
                return null;

            case DIV:
                return rightOne ? IrInstruction.copy(result, left) : null;

            default:
                return null;
        }
    }

    /** True if the operand is exactly the whole number given. */
    private static boolean isWhole(String operand, long value) {
        return Operands.isInteger(operand) && Operands.asLong(operand) == value;
    }
}
