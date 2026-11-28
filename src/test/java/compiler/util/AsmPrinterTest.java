package compiler.util;
import compiler.ir.IrInstruction;
import compiler.ir.IrOp;
import compiler.vm.Instruction;
import compiler.vm.OpCode;
import compiler.vm.VmProgram;
import org.junit.jupiter.api.Test;
import java.util.List;
import static compiler.codegen.VmTestUtil.listing;
import static org.junit.jupiter.api.Assertions.assertEquals;
/**
 * Phase 4 tests: the numbered listing.
 *
 * Owner: Lubna Zafar (0167)
 */
class AsmPrinterTest {
    @Test
    void addressesArePaddedToFourDigits() {
        assertEquals("0000", AsmPrinter.address(0));
        assertEquals("0007", AsmPrinter.address(7));
        assertEquals("0042", AsmPrinter.address(42));
        assertEquals("1234", AsmPrinter.address(1234));
    }
    @Test
    void aLineIsTheAddressThenTheInstruction() {
        assertEquals("0000 ADD", AsmPrinter.line(0, Instruction.of(OpCode.ADD)));
        assertEquals("0005 LOAD total", AsmPrinter.line(5, Instruction.of(OpCode.LOAD, "total")));
        assertEquals("0012 PUSH 7", AsmPrinter.line(12, Instruction.of(OpCode.PUSH, "7")));
    }
    @Test
    void aJumpShowsItsTargetAsAPaddedAddress() {
        assertEquals("0003 JMP 0009", AsmPrinter.line(3, Instruction.jump(OpCode.JMP, 9)));
        assertEquals("0003 JMP_FALSE 0012",
                AsmPrinter.line(3, Instruction.jump(OpCode.JMP_FALSE, 12)));
        assertEquals("0003 JMP_TRUE 0000",
                AsmPrinter.line(3, Instruction.jump(OpCode.JMP_TRUE, 0)));
    }
    @Test
    void aWholeProgramIsNumberedFromZero() {
        VmProgram program = new VmProgram(List.of(
                Instruction.of(OpCode.PUSH, "1"),
                Instruction.of(OpCode.STORE, "x"),
                Instruction.of(OpCode.HALT)));
        assertEquals("""
 0000 PUSH 1
 0001 STORE x
 0002 HALT
 """, AsmPrinter.print(program));
    }
    @Test
    void anEmptyProgramPrintsNothing() {
        assertEquals("", AsmPrinter.print(new VmProgram(List.of())));
    }
    @Test
    void theListingOfARealLoopCanBeFollowedByEye() {
        assertEquals(List.of(
                        "0000 LOAD a",
                        "0001 PUSH 0",
                        "0002 GT",
                        "0003 STORE t1",
                        "0004 LOAD t1",
                        "0005 JMP_FALSE 0009",
                        "0006 LOAD a",
                        "0007 PRINT",
                        "0008 JMP 0000",
                        "0009 HALT"),
                listing(IrInstruction.label("L1"),
                        IrInstruction.binary(IrOp.GT, "t1", "a", "0"),
                        IrInstruction.jumpIfFalse("t1", "L2"),
                        IrInstruction.print("a"),
                        IrInstruction.jump("L1"),
                        IrInstruction.label("L2")));
    }
    @Test
    void theJumpTargetsPointAtRealInstructions() {
        List<String> lines = listing(
                IrInstruction.jump("L1"),
                IrInstruction.print("\"skipped\""),
                IrInstruction.label("L1"),
                IrInstruction.print("\"after\""));
        assertEquals("0000 JMP 0003", lines.get(0));
        assertEquals("0003 PUSH \"after\"", lines.get(3),
                "address 3 really is where L1 landed");
    }
    @Test
    void everyAddressAppearsExactlyOnceAndInOrder() {
        List<String> lines = listing(
                IrInstruction.copy("x", "1"),
                IrInstruction.print("x"),
                IrInstruction.returnValue("x"));
        for (int i = 0; i < lines.size(); i++) {
            assertEquals(AsmPrinter.address(i), lines.get(i).substring(0, 4));
        }
    }
}
