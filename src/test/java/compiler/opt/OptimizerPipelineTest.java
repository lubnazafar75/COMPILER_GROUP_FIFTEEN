package compiler.opt;
import compiler.ir.IrInstruction;
import compiler.ir.IrOp;
import compiler.ir.IrProgram;
import org.junit.jupiter.api.Test;
import java.util.List;
import static compiler.opt.OptTestUtil.ir;
import static compiler.opt.OptTestUtil.lines;
import static compiler.opt.OptTestUtil.optimized;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
/**
 * Phase 5 end-to-end test: all the passes together, run until the program
 * stops changing.
 *
 * The program below is what Phase 3 produces for:
 *
 * int base = 2 * 3;
 * int total = base + 0;
 * int unused = 99;
 * if (total > 5 && total < 100) { print "big"; } else { print "small"; }
 * return total;
 *
 * Owner: Lubna Zafar (0167)
 */
class OptimizerPipelineTest {
    private static final IrInstruction[] PROGRAM = {
            IrInstruction.binary(IrOp.MUL, "t1", "2", "3"),
            IrInstruction.copy("base", "t1"),
            IrInstruction.binary(IrOp.ADD, "t2", "base", "0"),
            IrInstruction.copy("total", "t2"),
            IrInstruction.copy("unused", "99"),
            IrInstruction.binary(IrOp.GT, "t3", "total", "5"),
            IrInstruction.copy("t4", "t3"),
            IrInstruction.jumpIfFalse("t4", "L1"),
            IrInstruction.binary(IrOp.LT, "t5", "total", "100"),
            IrInstruction.copy("t4", "t5"),
            IrInstruction.label("L1"),
            IrInstruction.jumpIfFalse("t4", "L2"),
            IrInstruction.print("\"big\""),
            IrInstruction.jump("L3"),
            IrInstruction.label("L2"),
            IrInstruction.print("\"small\""),
            IrInstruction.label("L3"),
            IrInstruction.returnValue("total"),
    };
    @Test
    void theWholePipelineProducesTheExpectedProgram() {
        assertEquals(List.of(
                "total = 6",
                "t3 = 6 > 5",
                "t4 = t3",
                "if_false t3 goto L1",
                "t5 = total < 100",
                "t4 = t5",
                "L1:",
                "if_false t4 goto L2",
                "print \"big\"",
                "goto L3",
                "L2:",
                "print \"small\"",
                "L3:",
                "return total"), optimized(PROGRAM));
    }
    @Test
    void theProgramGetsShorter() {
        assertEquals(18, ir(PROGRAM).size());
        Optimizer optimizer = new Optimizer();
        assertEquals(14, optimizer.optimize(ir(PROGRAM)).size());
    }
    @Test
    void theReportSaysWhatHappened() {
        Optimizer optimizer = new Optimizer();
        optimizer.optimize(ir(PROGRAM));
        OptimizationReport report = optimizer.getReport();
        assertEquals(18, report.instructionsBefore());
        assertEquals(14, report.instructionsAfter());
        assertEquals(4, report.removed());
        assertEquals(22, report.percentRemoved());
        assertTrue(report.rounds() >= 2, "one round cannot find everything");
        assertTrue(report.totalChanges() > 0);
    }
    @Test
    void everyPassFiredOnThisProgram() {
        Optimizer optimizer = new Optimizer();
        optimizer.optimize(ir(PROGRAM));
        List<String> fired = optimizer.getReport().getEntries().stream()
                .map(OptimizationReport.Entry::pass).toList();
        assertTrue(fired.contains("Constant folding"));
        assertTrue(fired.contains("Algebraic simplification"));
        assertTrue(fired.contains("Copy propagation"));
        assertTrue(fired.contains("Dead code elimination"));
    }
    @Test
    void theUnusedVariableIsGone() {
        assertTrue(lines(ir(PROGRAM)).contains("unused = 99"));
        assertTrue(optimized(PROGRAM).stream().noneMatch(line -> line.contains("unused")));
    }
    @Test
    void optimizingTwiceGivesTheSameProgram() {
        assertEquals(optimized(PROGRAM), optimized(PROGRAM));
    }
    @Test
    void runningTheOptimizerOnItsOwnOutputChangesNothingMore() {
        IrProgram once = new Optimizer().optimize(ir(PROGRAM));
        IrProgram twice = new Optimizer().optimize(once);
        assertEquals(lines(once), lines(twice), "the first run already reached a fixed point");
    }
    @Test
    void anEmptyProgramIsLeftAlone() {
        assertEquals(List.of(), optimized());
    }
    @Test
    void aProgramWithNothingToImproveIsLeftAlone() {
        assertEquals(List.of("input n", "print n"),
                optimized(IrInstruction.input("n"), IrInstruction.print("n")));
    }
    @Test
    void theOptimizerStopsInsteadOfLoopingForEver() {
        Optimizer optimizer = new Optimizer();
        optimizer.optimize(ir(PROGRAM));
        assertTrue(optimizer.getReport().rounds() <= Optimizer.MAX_ROUNDS);
    }
    @Test
    void theStandardPassesRunInTheExpectedOrder() {
        List<String> names = new Optimizer().getPasses().stream()
                .map(Optimization::name).toList();
        assertEquals(List.of(
                "Constant folding",
                "Algebraic simplification",
                "Copy propagation",
                "Dead code elimination",
                "Jump optimization"), names);
    }
    @Test
    void anOptimizerCanBeGivenJustOnePass() {
        Optimizer only = new Optimizer(List.of(new ConstantFolder()));
        assertEquals(List.of("t1 = 5", "print a"),
                lines(only.optimize(ir(
                        IrInstruction.binary(IrOp.ADD, "t1", "2", "3"),
                        IrInstruction.print("a")))),
                "dead code elimination is not running, so t1 stays");}
}