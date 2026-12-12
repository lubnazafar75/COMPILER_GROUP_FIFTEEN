
package compiler.codegen;

import compiler.ir.IrProgram;
import compiler.vm.Value;
import compiler.vm.VirtualMachine;
import compiler.vm.VmProgram;

import java.io.PrintStream;
import java.io.Reader;
import java.io.StringReader;

/**
 * Phase 4 entry point: three-address code in, machine code out, and
 * optionally run.
 *
 * VmProgram code = Backend.compile(ir);
 * Value result = Backend.run(ir, System.out, new StringReader(""));
 *
 * It exists so that Main and the tests have one obvious thing to call,
 * instead of having to remember the order of LabelResolver, CodeGenerator
 * and VirtualMachine.
 *
 * Owner: Philip Essel (0157)
 */
public final class Backend {

    private Backend() { }

    /** Three-address code to machine code. */
    public static VmProgram compile(IrProgram ir) {
        return new CodeGenerator(ir).generate(ir);
    }

    /** Compiles and then runs, returning whatever RET gave back. */
    public static Value run(IrProgram ir, PrintStream out, Reader in) {
        return new VirtualMachine(out, in).run(compile(ir));
    }

    /** Compiles and runs with no input available. */
    public static Value run(IrProgram ir, PrintStream out) {
        return run(ir, out, new StringReader(""));
    }
}
