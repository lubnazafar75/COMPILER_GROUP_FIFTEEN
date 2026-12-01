
package compiler.vm;

import compiler.ir.IrInstruction;
import compiler.ir.IrOp;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.util.List;

import static compiler.codegen.VmTestUtil.lines;
import static compiler.codegen.VmTestUtil.output;
import static compiler.codegen.VmTestUtil.outputWithInput;
import static compiler.codegen.VmTestUtil.result;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Phase 4 tests: running the machine code and getting the right answers.
 *
 * Owner: Michael Addo (0159)
 */
class VirtualMachineTest {

    @Test
    void aConstantIsStoredThenPrinted() {
        assertEquals("7", output(
            IrInstruction.copy("x", "7"),
            IrInstruction.print("x")
        ));
    }

    @Test
    void arithmeticGivesTheRightAnswer() {
        assertEquals("7", output(
            IrInstruction.binary(IrOp.ADD, "t1", "3", "4"),
            IrInstruction.print("t1")
        ));

        assertEquals("12", output(
            IrInstruction.binary(IrOp.MUL, "t1", "3", "4"),
            IrInstruction.print("t1")
        ));

        assertEquals("1", output(
            IrInstruction.binary(IrOp.MOD, "t1", "7", "3"),
            IrInstruction.print("t1")
        ));
    }

    @Test
    void theOperandsComeOffTheStackInTheRightOrder() {
        // 10 - 4 must be 6, not -6.
        assertEquals("6", output(
            IrInstruction.binary(IrOp.SUB, "t1", "10", "4"),
            IrInstruction.print("t1")
        ));

        assertEquals("2", output(
            IrInstruction.binary(IrOp.DIV, "t1", "8", "4"),
            IrInstruction.print("t1")
        ));
    }

    @Test
    void nestedExpressionsWorkThroughTemporaries() {
        // (2 + 3) * 4
        assertEquals("20", output(
            IrInstruction.binary(IrOp.ADD, "t1", "2", "3"),
            IrInstruction.binary(IrOp.MUL, "t2", "t1", "4"),
            IrInstruction.print("t2")
        ));
    }

    @Test
    void unaryOperationsWork() {
        assertEquals("-5", output(
            IrInstruction.unary(IrOp.NEG, "t1", "5"),
            IrInstruction.print("t1")
        ));

        assertEquals("false", output(
            IrInstruction.binary(IrOp.LT, "t1", "2", "1"),
            IrInstruction.unary(IrOp.NOT, "t2", "t1"),
            IrInstruction.unary(IrOp.NOT, "t3", "t2"),
            IrInstruction.print("t3")
        ));
    }

    @Test
    void stringsAreJoinedAndPrintedWithoutQuotes() {
        assertEquals("hello world", output(
            IrInstruction.binary(IrOp.ADD, "t1", "\"hello \"", "\"world\""),
            IrInstruction.print("t1")
        ));
    }

    @Test
    void escapesInsideAStringAreTurnedBackIntoRealCharacters() {
        assertEquals(List.of("a", "b"), lines(
            IrInstruction.copy("s", "\"a\\nb\""),
            IrInstruction.print("s")
        ));
    }

    @Test
    void aJumpSkipsInstructions() {
        assertEquals("after", output(
            IrInstruction.jump("L1"),
            IrInstruction.print("\"skipped\""),
            IrInstruction.label("L1"),
            IrInstruction.print("\"after\"")
        ));
    }

    @Test
    void aConditionalJumpOnlySkipsWhenItShould() {
        // if_false (1 < 2) goto L1 -> condition is true, so no jump.
        assertEquals("printed", output(
            IrInstruction.binary(IrOp.LT, "t1", "1", "2"),
            IrInstruction.jumpIfFalse("t1", "L1"),
            IrInstruction.print("\"printed\""),
            IrInstruction.label("L1")
        ));

        // if_false (2 < 1) goto L1 -> condition is false, so it jumps.
        assertEquals("", output(
            IrInstruction.binary(IrOp.LT, "t1", "2", "1"),
            IrInstruction.jumpIfFalse("t1", "L1"),
            IrInstruction.print("\"printed\""),
            IrInstruction.label("L1")
        ));
    }

    @Test
    void aLoopRunsTheRightNumberOfTimes() {
        // n = 3; while (n > 0) { print n; n = n - 1; }
        assertEquals(List.of("3", "2", "1"), lines(
            IrInstruction.copy("n", "3"),
            IrInstruction.label("L1"),
            IrInstruction.binary(IrOp.GT, "t1", "n", "0"),
            IrInstruction.jumpIfFalse("t1", "L2"),
            IrInstruction.print("n"),
            IrInstruction.binary(IrOp.SUB, "t2", "n", "1"),
            IrInstruction.copy("n", "t2"),
            IrInstruction.jump("L1"),
            IrInstruction.label("L2")
        ));
    }

    @Test
    void inputIsReadAsTheRightKind() {
        assertEquals("8", outputWithInput("5\n",
            IrInstruction.input("n"),
            IrInstruction.binary(IrOp.ADD, "t1", "n", "3"),
            IrInstruction.print("t1")
        ));

        assertEquals("hello", outputWithInput("hello\n",
            IrInstruction.input("s"),
            IrInstruction.print("s")
        ));
    }

    @Test
    void returnGivesBackItsValue() {
        assertEquals(Value.ofInt(42), result(
            IrInstruction.copy("x", "42"),
            IrInstruction.returnValue("x")
        ));

        assertNull(
            result(IrInstruction.returnValue(null)),
            "a bare return has no value"
        );

        assertNull(
            result(IrInstruction.print("\"a\"")),
            "falling off the end has no value"
        );
    }

    @Test
    void returnStopsTheProgram() {
        assertEquals("before", output(
            IrInstruction.print("\"before\""),
            IrInstruction.returnValue(null),
            IrInstruction.print("\"after\"")
        ));
    }

    @Test
    void readingASlotNothingWasStoredInIsARuntimeError() {
        VmException error = assertThrows(
            VmException.class,
            () -> output(IrInstruction.print("nothing"))
        );

        assertTrue(error.getMessage().contains("nothing"));
    }

    @Test
    void dividingByZeroIsARuntimeError() {
        assertThrows(VmException.class, () -> output(
            IrInstruction.binary(IrOp.DIV, "t1", "1", "0"),
            IrInstruction.print("t1")
        ));
    }

    @Test
    void askingForInputThatIsNotThereIsARuntimeError() {
        assertThrows(
            VmException.class,
            () -> output(IrInstruction.input("n"))
        );
    }

    @Test
    void anEndlessLoopIsStoppedRatherThanHangingTheTests() {
        VmProgram endless = new VmProgram(
            List.of(Instruction.jump(OpCode.JMP, 0))
        );

        PrintStream sink = new PrintStream(
            new ByteArrayOutputStream(),
            true,
            StandardCharsets.UTF_8
        );

        VirtualMachine machine = new VirtualMachine(
            sink,
            new StringReader(""),
            1000
        );

        VmException error = assertThrows(
            VmException.class,
            () -> machine.run(endless)
        );

        assertTrue(error.getMessage().contains("1000 steps"));
    }

    @Test
    void theMachineCanBeAskedWhatIsInASlot() {
        PrintStream sink = new PrintStream(
            new ByteArrayOutputStream(),
            true,
            StandardCharsets.UTF_8
        );

        VirtualMachine machine = new VirtualMachine(
            sink,
            new StringReader("")
        );

        machine.run(compiler.codegen.Backend.compile(
            compiler.codegen.VmTestUtil.ir(
                IrInstruction.copy("x", "9")
            )
        ));

        assertEquals(Value.ofInt(9), machine.slot("x"));
        assertNull(machine.slot("nothing"));
        assertTrue(machine.steps() > 0);
    }

    @Test
    void constantsAreParsedIntoTheRightKind() {
        assertEquals(
            Value.ofInt(7),
            VirtualMachine.parseConstant("7")
        );

        assertEquals(
            Value.ofFloat(3.5),
            VirtualMachine.parseConstant("3.5")
        );

        assertEquals(
            Value.ofString("hi"),
            VirtualMachine.parseConstant("\"hi\"")
        );

        assertEquals(
            Value.ofString("a\nb"),
            VirtualMachine.parseConstant("\"a\\nb\"")
        );
    }
}
