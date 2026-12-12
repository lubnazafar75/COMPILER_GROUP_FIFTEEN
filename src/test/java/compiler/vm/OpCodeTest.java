
package compiler.vm;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Phase 4 tests: the instruction set and the questions the rest of the
 * code asks it.
 *
 * Owner: Egmine James (0163)
 */
class OpCodeTest {

    @Test
    void theOpcodesThatCarryAnOperand() {
        assertTrue(OpCode.PUSH.hasOperand());
        assertTrue(OpCode.LOAD.hasOperand());
        assertTrue(OpCode.STORE.hasOperand());
        assertTrue(OpCode.INPUT.hasOperand());
        assertTrue(OpCode.JMP.hasOperand());
        assertTrue(OpCode.JMP_FALSE.hasOperand());
        assertTrue(OpCode.JMP_TRUE.hasOperand());
    }

    @Test
    void theOpcodesThatCarryNone() {
        assertFalse(OpCode.ADD.hasOperand());
        assertFalse(OpCode.NEG.hasOperand());
        assertFalse(OpCode.PRINT.hasOperand());
        assertFalse(OpCode.RET.hasOperand());
        assertFalse(OpCode.HALT.hasOperand());
    }

    @Test
    void theBinaryOperationsPopTwoAndPushOne() {
        for (OpCode op : new OpCode[] {
                OpCode.ADD, OpCode.SUB, OpCode.MUL, OpCode.DIV,
                OpCode.MOD, OpCode.LT, OpCode.LE, OpCode.GT,
                OpCode.GE, OpCode.EQ, OpCode.NE
        }) {
            assertTrue(op.isBinary(), op + " should be binary");
            assertFalse(op.isUnary(), op + " should not be unary");
        }
    }

    @Test
    void negAndNotAreTheUnaryOnes() {
        assertTrue(OpCode.NEG.isUnary());
        assertTrue(OpCode.NOT.isUnary());
        assertFalse(OpCode.NEG.isBinary());
        assertFalse(OpCode.ADD.isUnary());
    }

    @Test
    void theThreeJumps() {
        assertTrue(OpCode.JMP.isJump());
        assertTrue(OpCode.JMP_FALSE.isJump());
        assertTrue(OpCode.JMP_TRUE.isJump());
        assertFalse(OpCode.LOAD.isJump());
        assertFalse(OpCode.RET.isJump());
    }

    @Test
    void stackOperationsAreNeitherBinaryNorUnary() {
        for (OpCode op : new OpCode[] {
                OpCode.PUSH, OpCode.LOAD, OpCode.STORE,
                OpCode.PRINT, OpCode.INPUT, OpCode.RET, OpCode.HALT
        }) {
            assertFalse(op.isBinary(), op + " is not an arithmetic operation");
            assertFalse(op.isUnary(), op + " is not an arithmetic operation");
        }
    }

    @Test
    void theInstructionSetHasEveryOperationTheIrNeeds() {
        // One machine operation for each Phase 3 arithmetic and comparison op.
        assertEquals(23, OpCode.values().length);
    }
}
