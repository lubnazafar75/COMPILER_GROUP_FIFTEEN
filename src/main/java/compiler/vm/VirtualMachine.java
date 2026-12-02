
package compiler.vm;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintStream;
import java.io.Reader;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.Map;

/**
 * HAD to change the commit message to help my team understand
 * Runs a VmProgram.
 *
 * The machine holds three things:
 *
 * - the STACK, where operands and answers sit while being worked on;
 * - the SLOTS, a name-to-value store for variables and temporaries;
 * - the PROGRAM COUNTER, the address of the next instruction.
 *
 * The loop is always the same: fetch the instruction at the program
 * counter, move the counter on by one, carry the instruction out. A jump
 * is simply an instruction that sets the counter to something else.
 *
 * A step limit stops a runaway loop from hanging the whole test run.
 *
 * Owner: Michael Addo (0159)
 */
public final class VirtualMachine {

    /** How many instructions may run before the machine gives up. */
    public static final int DEFAULT_STEP_LIMIT = 2_000_000;

    private final Deque<Value> stack = new ArrayDeque<>();
    private final Map<String, Value> slots = new HashMap<>();
    private final PrintStream out;
    private final BufferedReader in;
    private final int stepLimit;

    private int programCounter;
    private int steps;
    private Value result;

    public VirtualMachine(PrintStream out, Reader in) {
        this(out, in, DEFAULT_STEP_LIMIT);
    }

    public VirtualMachine(PrintStream out, Reader in, int stepLimit) {
        this.out = out;
        this.in = new BufferedReader(in);
        this.stepLimit = stepLimit;
    }

    /**
     * Runs the program from address 0 and returns the value given to
     * RET, or null if the program ended with HALT.
     */
    public Value run(VmProgram program) {
        programCounter = 0;
        steps = 0;
        stack.clear();
        slots.clear();
        result = null;

        while (programCounter < program.size()) {

            if (++steps > stepLimit) {
                throw new VmException(
                    "the program ran for more than " + stepLimit
                    + " steps and was stopped"
                );
            }

            Instruction instruction = program.at(programCounter);
            programCounter++;

            if (execute(instruction)) {
                return result;
            }
        }

        return result;
    }

    /** The value stored in a slot, or null. Used by tests. */
    public Value slot(String name) {
        return slots.get(name);
    }

    /** How many instructions the last run carried out. */
    public int steps() {
        return steps;
    }

    /** @return true if the program should stop. */
    private boolean execute(Instruction instruction) {
        OpCode op = instruction.op();

        if (op.isBinary()) {
            Value right = pop();
            Value left = pop();

            stack.push(apply(op, left, right));
            return false;
        }

        if (op.isUnary()) {
            Value value = pop();

            stack.push(op == OpCode.NEG ? value.negate() : value.not());
            return false;
        }

        switch (op) {

            case PUSH:
                stack.push(parseConstant(instruction.operand()));
                return false;

            case LOAD: {
                Value value = slots.get(instruction.operand());

                if (value == null) {
                    throw new VmException(
                        "'" + instruction.operand()
                        + "' was read before anything was stored in it"
                    );
                }

                stack.push(value);
                return false;
            }

            case STORE:
                slots.put(instruction.operand(), pop());
                return false;

            case JMP:
                programCounter = instruction.address();
                return false;

            case JMP_FALSE:
                if (!pop().asBool()) {
                    programCounter = instruction.address();
                }
                return false;

            case JMP_TRUE:
                if (pop().asBool()) {
                    programCounter = instruction.address();
                }
                return false;

            case PRINT:
                out.println(pop());
                return false;

            case INPUT:
                slots.put(instruction.operand(), readValue());
                return false;

            case RET:
                result = stack.isEmpty() ? null : stack.pop();
                return true;

            case HALT:
                return true;

            default:
                throw new VmException("unknown instruction: " + op);
        }
    }

    private Value apply(OpCode op, Value left, Value right) {
        switch (op) {

            case ADD:
                return left.add(right);

            case SUB:
                return left.subtract(right);

            case MUL:
                return left.multiply(right);

            case DIV:
                return left.divide(right);

            case MOD:
                return left.remainder(right);

            case LT:
                return left.lessThan(right);

            case LE:
                return left.lessOrEqual(right);

            case GT:
                return left.greaterThan(right);

            case GE:
                return left.greaterOrEqual(right);

            case EQ:
                return left.equalTo(right);

            default:
                return left.notEqualTo(right);
        }
    }

    private Value pop() {
        if (stack.isEmpty()) {
            throw new VmException(
                "the stack is empty; the generated code is wrong"
            );
        }

        return stack.pop();
    }

    /** Reads one line and turns it into an int, a float or a string. */
    private Value readValue() {
        String line;

        try {
            line = in.readLine();
        } catch (IOException e) {
            throw new VmException(
                "could not read input (" + e.getMessage() + ")"
            );
        }

        if (line == null) {
            throw new VmException(
                "the program asked for input but there was none left"
            );
        }

        line = line.trim();

        try {
            return Value.ofInt(Long.parseLong(line));
        } catch (NumberFormatException notAnInt) {

            try {
                return Value.ofFloat(Double.parseDouble(line));
            } catch (NumberFormatException notANumber) {
                return Value.ofString(line);
            }
        }
    }

    /**
     * Turns the text of a PUSH operand into a value. A string keeps the
     * quotes in the IR, so they are taken off here and the escapes the
     * scanner allowed are put back.
     */
    public static Value parseConstant(String text) {

        if (text.startsWith("\"")) {
            String body = text.substring(1, text.length() - 1);

            return Value.ofString(
                body
                    .replace("\\n", "\n")
                    .replace("\\t", "\t")
                    .replace("\\\"", "\"")
                    .replace("\\\\", "\\")
            );
        }

        if (text.indexOf('.') >= 0
                || text.indexOf('e') >= 0
                || text.indexOf('E') >= 0) {
            return Value.ofFloat(Double.parseDouble(text));
        }

        return Value.ofInt(Long.parseLong(text));
    }
}
