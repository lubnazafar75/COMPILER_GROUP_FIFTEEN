package compiler.opt;

import compiler.ir.IrInstruction;
import compiler.ir.IrOp;
import compiler.ir.IrProgram;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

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

    public static boolean isDead(IrInstruction instruction, Set<String> namesRead) {
        String written = writtenName(instruction);
        return written != null && !namesRead.contains(written);
    }

    public static Set<String> namesRead(IrProgram program) {
        Set<String> read = new HashSet<>();
        for (IrInstruction instruction : program.instructions()) {
            IrOp op = instruction.op();
            if (op == IrOp.LABEL || op == IrOp.JUMP) {
                continue;
            }
            addIfName(read, instruction.left());
            if (op != IrOp.JUMP_IF_FALSE && op != IrOp.JUMP_IF_TRUE) {
                addIfName(read, instruction.right());
            }
        }
        return read;
    }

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
