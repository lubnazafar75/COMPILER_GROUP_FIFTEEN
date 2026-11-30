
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
