
package compiler.vm;

/**
 * A value while the program is running.
 *
 * Phase 4 runtime value representation.
 */
public final class Value {

    public enum Kind {
        INT, FLOAT, STRING, BOOL
    }

    public static final Value TRUE =
            new Value(Kind.BOOL, 0, 0, null, true);

    public static final Value FALSE =
            new Value(Kind.BOOL, 0, 0, null, false);

    private final Kind kind;
    private final long intValue;
    private final double floatValue;
    private final String stringValue;
    private final boolean boolValue;

    private Value(Kind kind, long i, double f, String s, boolean b) {
        this.kind = kind;
        this.intValue = i;
        this.floatValue = f;
        this.stringValue = s;
        this.boolValue = b;
    }
}
