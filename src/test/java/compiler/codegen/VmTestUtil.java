package compiler.codegen;
import compiler.ir.IrInstruction;
import compiler.ir.IrProgram;
import compiler.util.AsmPrinter;
import compiler.vm.Value;
import compiler.vm.VirtualMachine;
import compiler.vm.VmProgram;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.util.List;
/**
 * Shared helpers for every Phase 4 test class.
 *
 * The tests build three-address code BY HAND with the IrInstruction
 * factory methods, instead of writing mini-language source. That keeps a
 * Phase 4 test about Phase 4: if one fails, the fault is in the code
 * generator or the machine, not in the scanner, parser or checker.
 *
 *     run(IrInstruction.copy("x", "2"),
 *         IrInstruction.print("x"))        ->  output "2"
 *
 * Owner: Oliver Sedinam Agbenyadzi (0170)
 */
public final class VmTestUtil {
    private VmTestUtil() { }
    /** Builds an IR program from instructions written out in the test. */
    public static IrProgram ir(IrInstruction... instructions) {
        return new IrProgram(List.of(instructions));
    }
    /** The machine code for those instructions. */
    public static VmProgram compile(IrInstruction... instructions) {
        return Backend.compile(ir(instructions));
    }
    /** The machine code as a list of lines, without the addresses. */
    public static List<String> code(IrInstruction... instructions) {
        return compile(instructions).instructions().stream()
                .map(Object::toString)
                .toList();
    }
    /** The numbered listing, as AsmPrinter would show it. */
    public static List<String> listing(IrInstruction... instructions) {
        return AsmPrinter.print(compile(instructions)).lines().toList();
    }
    /** Everything the program printed, with no trailing newline. */
    public static String output(IrInstruction... instructions) {
        return outputWithInput("", instructions);
    }
the files you add
    /** The same, with text available to the program's input statements. */
    public static String outputWithInput(String input, IrInstruction... instructions) {
        ByteArrayOutputStream captured = new ByteArrayOutputStream();
        PrintStream out = new PrintStream(captured, true, StandardCharsets.UTF_8);
        new VirtualMachine(out, new StringReader(input)).run(compile(instructions));
        return captured.toString(StandardCharsets.UTF_8).stripTrailing();
    }
    /** Each printed line as a separate entry. */
    public static List<String> lines(IrInstruction... instructions) {
        String text = output(instructions);
        return text.isEmpty() ? List.of() : List.of(text.split("\n"));
    }
    /** The value the program returned, or null if it just stopped. */
    public static Value result(IrInstruction... instructions) {
        PrintStream sink = new PrintStream(new ByteArrayOutputStream(), true, StandardCharsets.UTF_8);
        return new VirtualMachine(sink, new StringReader("")).run(compile(instructions));
      }
}
