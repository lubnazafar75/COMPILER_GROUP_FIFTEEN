
package compiler.opt;

import compiler.ir.IrProgram;

/**
 * One optimization pass.
 *
 * A pass reads a three-address program and returns a better one. It never
 * changes the program it was given: it builds a new list. That makes a
 * pass easy to test on its own, and it means the Optimizer can run the
 * passes in any order without one pass spoiling another's input.
 *
 * Every pass also reports HOW MANY changes it made. The Optimizer uses
 * that number twice: to decide whether another round is worth running,
 * and to build the report that --opt prints.
 *
 * Owner: Egmine James (0163)
 */
public interface Optimization {

    /** The pass's name, as it appears in the report. */
    String name();

    /** Runs the pass once over the whole program. */
    Result apply(IrProgram program);

    /**
     * What a pass gives back: the new program, and how many changes it
     * made getting there. changes == 0 means the program was left alone.
     */
    record Result(IrProgram program, int changes) {

        /** For a pass that found nothing to do. */
        public static Result unchanged(IrProgram program) {
            return new Result(program, 0);
        }

        public boolean changedAnything() {
            return changes > 0;
        }
    }
}
