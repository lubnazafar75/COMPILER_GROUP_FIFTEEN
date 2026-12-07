package compiler.codegen;

import compiler.ir.IrInstruction;
import compiler.ir.IrOp;
import compiler.vm.VmException;
import org.junit.jupiter.api.Test;

import static compiler.codegen.VmTestUtil.ir;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LabelResolverTest {
    @Test
    void aLabelAtTheVeryStartIsAddressZero() {
        LabelResolver labels = new LabelResolver(ir(
                IrInstruction.label("L1"),
                IrInstruction.print("x")));
        assertEquals(0, labels.addressOf("L1"));
    }

    @Test
    void aLabelCountsTheMachineInstructionsBeforeIt() {
        LabelResolver labels = new LabelResolver(ir(
                IrInstruction.print("x"),
                IrInstruction.label("L1")));
        assertEquals(2, labels.addressOf("L1"));
    }

    @Test
    void aLabelItselfTakesNoSpace() {
        LabelResolver labels = new LabelResolver(ir(
                IrInstruction.label("L1"),
                IrInstruction.label("L2"),
                IrInstruction.label("L3")));
        assertEquals(0, labels.addressOf("L1"));
        assertEquals(0, labels.addressOf("L2"));
        assertEquals(0, labels.addressOf("L3"));
    }

    @Test
    void everyKindOfIrInstructionHasAKnownSize() {
        assertEquals(0, LabelResolver.sizeOf(IrInstruction.label("L1")));
        assertEquals(4, LabelResolver.sizeOf(
                IrInstruction.binary(IrOp.ADD, "t1", "a", "b")), "LOAD, LOAD, ADD, STORE");
        assertEquals(3, LabelResolver.sizeOf(
                IrInstruction.unary(IrOp.NEG, "t1", "a")), "LOAD, NEG, STORE");
        assertEquals(2, LabelResolver.sizeOf(IrInstruction.copy("x", "t1")), "LOAD, STORE");
        assertEquals(1, LabelResolver.sizeOf(IrInstruction.jump("L1")), "JMP");
        assertEquals(2, LabelResolver.sizeOf(
                IrInstruction.jumpIfFalse("t1", "L1")), "LOAD, JMP_FALSE");
        assertEquals(2, LabelResolver.sizeOf(IrInstruction.print("x")), "LOAD, PRINT");
        assertEquals(1, LabelResolver.sizeOf(IrInstruction.input("n")), "INPUT");
        assertEquals(2, LabelResolver.sizeOf(IrInstruction.returnValue("t1")), "LOAD, RET");
        assertEquals(1, LabelResolver.sizeOf(IrInstruction.returnValue(null)), "RET");
    }

    @Test
    void aForwardJumpFindsItsLabel() {
        LabelResolver labels = new LabelResolver(ir(
                IrInstruction.jump("L1"),
                IrInstruction.print("x"),
                IrInstruction.label("L1")));
        assertEquals(3, labels.addressOf("L1"));
    }

    @Test
    void aBackwardJumpFindsItsLabelToo() {
        LabelResolver labels = new LabelResolver(ir(
                IrInstruction.label("L1"),
                IrInstruction.print("x"),
                IrInstruction.jump("L1")));
        assertEquals(0, labels.addressOf("L1"));
    }

    @Test
    void severalLabelsEachGetTheirOwnAddress() {
        LabelResolver labels = new LabelResolver(ir(
                IrInstruction.label("L1"),
                IrInstruction.print("a"),
                IrInstruction.label("L2"),
                IrInstruction.print("b"),
                IrInstruction.label("L3")));
        assertEquals(0, labels.addressOf("L1"));
        assertEquals(2, labels.addressOf("L2"));
        assertEquals(4, labels.addressOf("L3"));
        assertEquals(3, labels.count());
    }

    @Test
    void knowsWhichLabelsItHasSeen() {
        LabelResolver labels = new LabelResolver(ir(IrInstruction.label("L1")));
        assertTrue(labels.knows("L1"));
        assertFalse(labels.knows("L9"));
    }

    @Test
    void aJumpToALabelThatDoesNotExistIsAnError() {
        LabelResolver labels = new LabelResolver(ir(IrInstruction.print("x")));
        VmException error = assertThrows(VmException.class, () -> labels.addressOf("L9"));
        assertTrue(error.getMessage().contains("L9"));
    }

    @Test
    void anEmptyProgramHasNoLabels() {
        assertEquals(0, new LabelResolver(ir()).count());
    }
}
