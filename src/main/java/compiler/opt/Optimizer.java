package compiler.opt;

import compiler.ir.IrProgram;

import java.util.List;

/**
 * Phase 5 entry point: runs the passes over and over until the program
 * stops changing.
 *
 *     Optimizer optimizer = new Optimizer();
 *     IrProgram better = optimizer.optimize(ir);
 *     System.out.print(optimizer.getReport());
 *
 * Why repeat? Because the passes feed each other. One round of this:
 *
 *     t1 = 2 + 3        constant folding     t1 = 5
 *     t2 = t1           copy propagation     t2 = 5    (t1 replaced)
 *     x  = t2 * 1       algebraic rule       x  = t2 -> x = 5
 *
 * leaves t1 and t2 with nobody reading them, which only the NEXT round's
 * dead code elimination can see. Two rounds do far more than twice one.
 *
 * The loop stops when a whole round makes no change, which is the proof
 * that nothing more is to be had. A round limit guards against a pair of
 * passes that might otherwise undo each other for ever.
 *
 * Owner: Philip Essel (0157)
 */
public final class Optimizer {

    /** The most rounds to run before giving up. */
    public static final int MAX_ROUNDS = 10;

    private final List<Optimization> passes;
    private final OptimizationReport report = new OptimizationReport();

    /** The standard set of passes, in the order they run. */
    public Optimizer() {
        this(List.of(
                new ConstantFolder(),
                new AlgebraicSimplifier(),
                new CopyPropagator(),
                new DeadCodeEliminator(),
                new JumpOptimizer()));
    }

    /** A chosen set of passes. Used by the tests to isolate one pass. */
    public Optimizer(List<Optimization> passes) {
        this.passes = List.copyOf(passes);
    }

    /** Improves the program as far as the passes can take it. */
    public IrProgram optimize(IrProgram program) {
        int before = program.size();
        IrProgram current = program;
        int rounds = 0;

        while (rounds < MAX_ROUNDS) {
            int changesThisRound = 0;
            for (Optimization pass : passes) {
                Optimization.Result result = pass.apply(current);
                current = result.program();
                changesThisRound += result.changes();
                report.record(pass.name(), result.changes());
            }
            rounds++;
            if (changesThisRound == 0) {
                break;
            }
        }

        report.setSizes(before, current.size());
        report.setRounds(rounds);
        return current;
    }

    /** What the passes did. Only meaningful after optimize() has run. */
    public OptimizationReport getReport() {
        return report;
    }

    /** The passes this optimizer runs, in order. */
    public List<Optimization> getPasses() {
        return passes;
    }
}
