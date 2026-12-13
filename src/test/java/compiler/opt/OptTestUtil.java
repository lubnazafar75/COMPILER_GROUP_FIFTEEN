package compiler.opt;
import compiler.ir.IrInstruction;
import compiler.ir.IrProgram;
import compiler.util.IrPrinter;
import java.util.List;
/**
 * Shared helpers for every Phase 5 test class.
 *
 * The tests write three-address code BY HAND with the IrInstruction
 * factory methods, rather than compiling mini-language source. A Phase 5
 * test is then about Phase 5: if it fails, the fault is in an
 * optimization pass, not in the scanner, parser, checker or IR builder.
 *
 * after(new ConstantFolder(),
 * IrInstruction.binary(IrOp.ADD, "t1", "2", "3"))
 * -> ["t1 = 5"]
 *
 * Owner: Lubna Zafar (0167)
 */
public final class OptTestUtil {
    private OptTestUtil() { }
    /** Builds a program from instructions written out in the test. */
    public static IrProgram ir(IrInstruction... instructions) {
        return new IrProgram(List.of(instructions));
    }
    /** The printed lines of a program, trimmed, one per instruction. */
    public static List<String> lines(IrProgram program) {
        return IrPrinter.print(program).lines().map(String::trim).toList();
    }
    /** Runs one pass once and returns the resulting lines. */
    public static List<String> after(Optimization pass, IrInstruction... instructions) {
        return lines(pass.apply(ir(instructions)).program());
    }
    /** How many changes one pass makes in a single run. */
    public static int changes(Optimization pass, IrInstruction... instructions) {
        return pass.apply(ir(instructions)).changes();
    }
    /** Runs the whole optimizer and returns the resulting lines. */
    public static List<String> optimized(IrInstruction... instructions) {
        return lines(new Optimizer().optimize(ir(instructions)));
    }
    /** True if the pass leaves the program exactly as it was. */
    public static boolean unchangedBy(Optimization pass, IrInstruction... instructions) {
        Optimization.Result result = pass.apply(ir(instructions));
        return result.changes() == 0
                && lines(result.program()).equals(lines(ir(instructions)));
    }
}
