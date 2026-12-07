
package compiler.codegen;

import compiler.ir.IrInstruction;
import compiler.ir.IrOp;
import compiler.vm.Value;
import org.junit.jupiter.api.Test;

import java.util.List;

import static compiler.codegen.VmTestUtil.lines;
import static compiler.codegen.VmTestUtil.listing;
import static compiler.codegen.VmTestUtil.outputWithInput;
import static compiler.codegen.VmTestUtil.result;
import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Phase 4 end-to-end test: a whole program in three-address form, taken
 * through code generation and then actually run.
 *
 * The three-address code below is what Phase 3 produces for:
 *
 *     int total = 0;
 *     int n;
 *     input n;
 *     while (n > 0) {
 *         total = total + n;
 *         n = n - 1;
 *     }
 *     print total;
 *     return total;
 *
 * Owner: Philip Essel (0157)
 */
class BackendPipelineTest {

    private static final IrInstruction[] SUM_TO_N = {
            IrInstruction.copy("total", "0"),
            IrInstruction.input("n"),
            IrInstruction.label("L1"),
            IrInstruction.binary(IrOp.GT, "t1", "n", "0"),
            IrInstruction.jumpIfFalse("t1", "L2"),
            IrInstruction.binary(IrOp.ADD, "t2", "total", "n"),
            IrInstruction.copy("total", "t2"),
            IrInstruction.binary(IrOp.SUB, "t3", "n", "1"),
            IrInstruction.copy("n", "t3"),
            IrInstruction.jump("L1"),
            IrInstruction.label("L2"),
            IrInstruction.print("total"),
            IrInstruction.returnValue("total"),
    };

    @Test
    void theProgramProducesTheExpectedMachineCode() {
        assertEquals(List.of(
                        "0000 PUSH 0",
                        "0001 STORE total",
                        "0002 INPUT n",
                        "0003 LOAD n",
                        "0004 PUSH 0",
                        "0005 GT",
                        "0006 STORE t1",
                        "0007 LOAD t1",
                        "0008 JMP_FALSE 0022",
                        "0009 LOAD total",
                        "0010 LOAD n",
                        "0011 ADD",
                        "0012 STORE t2",
                        "0013 LOAD t2",
                        "0014 STORE total",
                        "0015 LOAD n",
                        "0016 PUSH 1",
                        "0017 SUB",
                        "0018 STORE t3",
                        "0019 LOAD t3",
                        "0020 STORE n",
                        "0021 JMP 0003",
                        "0022 LOAD total",
                        "0023 PRINT",
                        "0024 LOAD total",
                        "0025 RET",
                        "0026 HALT"),
                listing(SUM_TO_N));
    }

    @Test
    void runningItAddsUpTheNumbers() {
        // 5 + 4 + 3 + 2 + 1 = 15
        assertEquals("15", outputWithInput("5\n", SUM_TO_N));
        assertEquals("55", outputWithInput("10\n", SUM_TO_N));
    }

    @Test
    void theLoopIsSkippedEntirelyWhenTheInputIsZero() {
        assertEquals("0", outputWithInput("0\n", SUM_TO_N));
    }

    @Test
    void theReturnedValueIsTheTotal() {
        assertEquals(Value.ofInt(15), new compiler.vm.VirtualMachine(
                new java.io.PrintStream(java.io.OutputStream.nullOutputStream()),
                new java.io.StringReader("5\n"))
                .run(Backend.compile(VmTestUtil.ir(SUM_TO_N))));
    }

    @Test
    void aProgramWithIfElseTakesTheRightBranch() {
        // if (n == 2) print "two"; else print "other";
        IrInstruction[] branch = {
                IrInstruction.copy("n", "2"),
                IrInstruction.binary(IrOp.EQ, "t1", "n", "2"),
                IrInstruction.jumpIfFalse("t1", "L1"),
                IrInstruction.print("\"two\""),
                IrInstruction.jump("L2"),
                IrInstruction.label("L1"),
                IrInstruction.print("\"other\""),
                IrInstruction.label("L2"),
        };
        assertEquals(List.of("two"), lines(branch));
    }

    @Test
    void compilingTwiceGivesTheSameCode() {
        assertEquals(listing(SUM_TO_N), listing(SUM_TO_N));
    }

    @Test
    void theResultIsNullWhenTheProgramJustStops() {
        assertEquals(null, result(IrInstruction.copy("x", "1")));
    }
}
