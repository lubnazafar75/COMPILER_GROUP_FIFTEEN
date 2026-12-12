
package compiler.vm;

/**
 * The instruction set of the mini-language virtual machine.
 *
 * The machine is a STACK machine. It has no registers. Values are pushed
 * onto a stack, an operation pops what it needs and pushes its answer:
 *
 *     a + b      becomes      LOAD a      stack: [a]
 *                             LOAD b      stack: [a, b]
 *                             ADD         stack: [a+b]
 *
 * Named values (variables from the program and temporaries t1, t2, ...
 * from Phase 3) live in a separate store, reached by LOAD and STORE.
 *
 * Owner: Egmine James (0163)
 */
public enum OpCode {

    /** Push a constant written in the instruction: PUSH 7, PUSH "hi". */
    PUSH(true),

    /** Push the value of a named slot onto the stack: LOAD total. */
    LOAD(true),

    /** Pop the top of the stack into a named slot: STORE total. */
    STORE(true),

    // Pop two values, push one answer.
    ADD(false), SUB(false), MUL(false), DIV(false), MOD(false),
    LT(false), LE(false), GT(false), GE(false), EQ(false), NE(false),

    // Pop one value, push one answer.
    NEG(false), NOT(false),

    /** Jump to an instruction address: JMP 12. */
    JMP(true),

    /** Pop a bool; jump if it is false: JMP_FALSE 12. */
    JMP_FALSE(true),

    /** Pop a bool; jump if it is true: JMP_TRUE 12. */
    JMP_TRUE(true),

    /** Pop a value and write it to the output. */
    PRINT(false),

    /** Read a line from the input into a named slot: INPUT n. */
    INPUT(true),

    /** Pop a value and stop; it becomes the program's result. */
    RET(false),

    /** Stop with no result. Always the last instruction. */
    HALT(false);

    private final boolean hasOperand;

    OpCode(boolean hasOperand) {
        this.hasOperand = hasOperand;
    }

    /** True if this opcode is written with something after it. */
    public boolean hasOperand() {
        return hasOperand;
    }

    /** True for the operations that pop two values and push one. */
    public boolean isBinary() {
        return ordinal() >= ADD.ordinal() && ordinal() <= NE.ordinal();
    }

    /** True for NEG and NOT, which pop one value and push one. */
    public boolean isUnary() {
        return this == NEG || this == NOT;
    }

    /** True for the three jumps, whose operand is an address. */
    public boolean isJump() {
        return this == JMP || this == JMP_FALSE || this == JMP_TRUE;
    }
}
