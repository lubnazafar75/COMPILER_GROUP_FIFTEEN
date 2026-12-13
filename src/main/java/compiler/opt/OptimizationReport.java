
package compiler.opt;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * What the optimizer did, so it can be shown rather than just claimed.
 *
 *     Optimization report
 *       Instructions before : 33
 *       Instructions after  : 21
 *       Removed             : 12 (36%)
 *
 *       Constant folding        4
 *       Algebraic simplification 1
 *       Copy propagation        6
 *       Dead code elimination   5
 *       Jump optimization       2
 *       Rounds                  3
 *
 * Owner: Egmine James (0163)
 */
public final class OptimizationReport {

    /** One line of the report: a pass and how often it fired. */
    public record Entry(String pass, int changes) { }

    private final List<Entry> entries = new ArrayList<>();
    private int before;
    private int after;
    private int rounds;

    /** Adds the changes a pass made, or adds to its total if seen before. */
    public void record(String pass, int changes) {
        if (changes <= 0) {
            return;
        }

        for (int i = 0; i < entries.size(); i++) {
            if (entries.get(i).pass().equals(pass)) {
                entries.set(i, new Entry(pass, entries.get(i).changes() + changes));
                return;
            }
        }

        entries.add(new Entry(pass, changes));
    }

    public void setSizes(int before, int after) {
        this.before = before;
        this.after = after;
    }

    public void setRounds(int rounds) {
        this.rounds = rounds;
    }

    public List<Entry> getEntries() {
        return Collections.unmodifiableList(entries);
    }

    public int instructionsBefore() {
        return before;
    }

    public int instructionsAfter() {
        return after;
    }

    public int removed() {
        return before - after;
    }

    public int rounds() {
        return rounds;
    }

    /** How many changes all the passes made together. */
    public int totalChanges() {
        int total = 0;

        for (Entry entry : entries) {
            total += entry.changes();
        }

        return total;
    }

    /** True if the optimizer found nothing at all to improve. */
    public boolean isEmpty() {
        return entries.isEmpty();
    }

    /** The percentage of instructions removed, rounded down. */
    public int percentRemoved() {
        return before == 0 ? 0 : (removed() * 100) / before;
    }

    @Override
    public String toString() {
        StringBuilder out = new StringBuilder();

        out.append("Optimization report\n");
        out.append(String.format("  Instructions before : %d%n", before));
        out.append(String.format("  Instructions after  : %d%n", after));
        out.append(String.format("  Removed             : %d (%d%%)%n", removed(), percentRemoved()));

        if (entries.isEmpty()) {
            out.append("  Nothing to improve.\n");
            return out.toString();
        }

        out.append('\n');

        for (Entry entry : entries) {
            out.append(String.format("  %-26s %d%n", entry.pass(), entry.changes()));
        }

        out.append(String.format("  %-26s %d%n", "Rounds", rounds));

        return out.toString();
    }
}
