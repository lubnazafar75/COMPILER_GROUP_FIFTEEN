package compiler.util;
import compiler.vm.Instruction;
import compiler.vm.VmProgram;
/**
 * Prints machine code as a numbered listing, so the jumps can be
 * followed by eye:
 *
 * 0000 PUSH 0
 * 0001 STORE count
 * 0002 LOAD count
 * 0003 LOAD limit
 * 0004 LT
 * 0005 STORE t1
 * 0006 LOAD t1
 * 0007 JMP_FALSE 0020
 *
 * The number on the left is the ADDRESS, which is what a jump operand
 * refers to. Addresses are padded to four digits so the column lines up.
 *
 * Owner: Lubna Zafar (0167)
 */
public final class AsmPrinter {
    private AsmPrinter() { }
    /** The whole program, one instruction per line, ending with a newline. */
    public static String print(VmProgram program) {
        StringBuilder out = new StringBuilder();
        for (int address = 0; address < program.size(); address++) {
            out.append(line(address, program.at(address))).append('\n');
        }
        return out.toString();
    }
    /** One numbered line, without the newline. */
    public static String line(int address, Instruction instruction) {
        return address(address) + " " + text(instruction);
    }
    /** An address as four digits: 7 becomes "0007". */
    public static String address(int address) {
        return String.format("%04d", address);
    }
    /** The instruction itself; a jump shows its target as an address. */
    private static String text(Instruction instruction) {
        if (instruction.op().isJump()) {
            return instruction.op().name() + " " + address(instruction.address());
        }
        return instruction.toString();
    }
}