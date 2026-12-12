package compiler.vm;

/**
 * A value while the program is running.
 *
 * Phase 3 worked out TYPES without ever holding a value. This class holds
 * the actual numbers and text, and does the arithmetic. The four kinds
 * match the Phase 3 types that can reach the machine: int, float, string
 * and bool.
 *
 * An int and a float mixed in one operation give a float, the same rule
 * the checker used. Division or remainder by zero is a runtime error,
 * because the checker cannot know in advance that the divisor is zero.
 *
 * Owner: Baria Mahmood (0169)
 */
public final class Value {

    public enum Kind { INT, FLOAT, STRING, BOOL }

    public static final Value TRUE = new Value(Kind.BOOL, 0, 0, null, true);
    public static final Value FALSE = new Value(Kind.BOOL, 0, 0, null, false);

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

    public static Value ofInt(long value) {
        return new Value(Kind.INT, value, 0, null, false);
    }

    public static Value ofFloat(double value) {
        return new Value(Kind.FLOAT, 0, value, null, false);
    }

    public static Value ofString(String value) {
        return new Value(Kind.STRING, 0, 0, value, false);
    }

    public static Value ofBool(boolean value) {
        return value ? TRUE : FALSE;
    }

    public Kind kind() {
        return kind;
    }

    public boolean isNumeric() {
        return kind == Kind.INT || kind == Kind.FLOAT;
    }

    public long asInt() {
        require(kind == Kind.INT, "expected an int but found " + kind);
        return intValue;
    }

    /** The value as a double; an int widens to a double. */
    public double asNumber() {
        if (kind == Kind.INT) {
            return intValue;
        }
        require(kind == Kind.FLOAT, "expected a number but found " + kind);
        return floatValue;
    }

    public String asString() {
        require(kind == Kind.STRING, "expected a string but found " + kind);
        return stringValue;
    }

    public boolean asBool() {
        require(kind == Kind.BOOL, "expected a bool but found " + kind);
        return boolValue;
    }

    // ---- arithmetic ----------------------------------------------------

    public Value add(Value other) {
        if (kind == Kind.STRING && other.kind == Kind.STRING) {
            return ofString(stringValue + other.stringValue);
        }
        return arithmetic(other, "+");
    }

    public Value subtract(Value other) {
        return arithmetic(other, "-");
    }

    public Value multiply(Value other) {
        return arithmetic(other, "*");
    }

    public Value divide(Value other) {
        requireZeroSafe(other, "divide by zero");
        return arithmetic(other, "/");
    }

    public Value remainder(Value other) {
        requireZeroSafe(other, "remainder by zero");
        return arithmetic(other, "%");
    }

    public Value negate() {
        if (kind == Kind.INT) {
            return ofInt(-intValue);
        }
        require(kind == Kind.FLOAT, "cannot negate a " + kind);
        return ofFloat(-floatValue);
    }

    public Value not() {
        return ofBool(!asBool());
    }

    // ---- comparison -----------------------------------------------------

    public Value lessThan(Value other) {
        return ofBool(compareNumbers(other) < 0);
    }

    public Value lessOrEqual(Value other) {
        return ofBool(compareNumbers(other) <= 0);
    }

    public Value greaterThan(Value other) {
        return ofBool(compareNumbers(other) > 0);
    }

    public Value greaterOrEqual(Value other) {
        return ofBool(compareNumbers(other) >= 0);
    }

    public Value equalTo(Value other) {
        return ofBool(isEqual(other));
    }

    public Value notEqualTo(Value other) {
        return ofBool(!isEqual(other));
    }

    private boolean isEqual(Value other) {
        if (isNumeric() && other.isNumeric()) {
            return asNumber() == other.asNumber();
        }
        if (kind != other.kind) {
            return false;
        }
        if (kind == Kind.STRING) {
            return stringValue.equals(other.stringValue);
        }
        return boolValue == other.boolValue;
    }

    private int compareNumbers(Value other) {
        require(isNumeric() && other.isNumeric(),
                "cannot compare " + kind + " with " + other.kind);
        return Double.compare(asNumber(), other.asNumber());
    }

    // ---- helpers ---------------------------------------------------------

    /** Both ints give an int; any float gives a float. */
    private Value arithmetic(Value other, String operator) {
        require(isNumeric() && other.isNumeric(),
                "cannot use '" + operator + "' with " + kind + " and " + other.kind);

        if (kind == Kind.INT && other.kind == Kind.INT) {
            long a = intValue;
            long b = other.intValue;
            switch (operator) {
                case "+": return ofInt(a + b);
                case "-": return ofInt(a - b);
                case "*": return ofInt(a * b);
                case "/": return ofInt(a / b);
                default:  return ofInt(a % b);
            }
        }
        double a = asNumber();
        double b = other.asNumber();
        switch (operator) {
            case "+": return ofFloat(a + b);
            case "-": return ofFloat(a - b);
            case "*": return ofFloat(a * b);
            case "/": return ofFloat(a / b);
            default:  return ofFloat(a % b);
        }
    }

    private void requireZeroSafe(Value other, String message) {
        if (other.isNumeric() && other.asNumber() == 0) {
            throw new VmException(message);
        }
    }

    private static void require(boolean condition, String message) {
        if (!condition) {
            throw new VmException(message);
        }
    }

    /** How the value appears when the program prints it. */
    @Override
    public String toString() {
        switch (kind) {
            case INT:    return Long.toString(intValue);
            case FLOAT:  return formatFloat(floatValue);
            case STRING: return stringValue;
            default:     return Boolean.toString(boolValue);
        }
    }

    /** 2.0 prints as "2.0", not "2.0000000001" or "2". */
    private static String formatFloat(double value) {
        if (value == Math.rint(value) && !Double.isInfinite(value)) {
            return String.format("%.1f", value);
        }
        return Double.toString(value);
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof Value value)) {
            return false;
        }
        return kind == value.kind && isEqual(value);
    }

    @Override
    public int hashCode() {
        return toString().hashCode() * 31 + kind.hashCode();
    }
}
