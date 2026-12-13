
package compiler.opt;

/**
 * Questions the optimizer asks about an operand.
 *
 * In the three-address code an operand is just text. It can be:
 *
 *     7, -3, 2.5        a number written in the program
 *     "hello"           a string written in the program (quotes included)
 *     t1, t2            a temporary the compiler invented
 *     count, total      a variable the programmer declared
 *     null              not used by this instruction
 *
 * Nearly every pass needs to tell these apart, so the tests live in one
 * place instead of being written out again in each pass.
 *
 * Owner: Egmine James (0163)
 */
public final class Operands {

    private Operands() { }

    /** True for a number written in the program: 7, -3, 2.5 */
    public static boolean isNumber(String operand) {
        if (operand == null || operand.isEmpty()) {
            return false;
        }

        char first = operand.charAt(0);

        if (!Character.isDigit(first) && first != '-' && first != '.') {
            return false;
        }

        try {
            Double.parseDouble(operand);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    /** True for a whole number: 7 or -3, but not 2.5 */
    public static boolean isInteger(String operand) {
        if (!isNumber(operand)) {
            return false;
        }

        return operand.indexOf('.') < 0
                && operand.indexOf('e') < 0
                && operand.indexOf('E') < 0;
    }

    /** True for a string written in the program, quotes and all. */
    public static boolean isStringLiteral(String operand) {
        return operand != null
                && operand.length() >= 2
                && operand.charAt(0) == '"'
                && operand.charAt(operand.length() - 1) == '"';
    }

    /** True for anything written in the program rather than computed. */
    public static boolean isConstant(String operand) {
        return isNumber(operand) || isStringLiteral(operand);
    }

    /** True for the name of a slot: a variable or a temporary. */
    public static boolean isName(String operand) {
        return operand != null && !operand.isEmpty() && !isConstant(operand);
    }

    /** True for a name the compiler invented: t1, t2, t13 ... */
    public static boolean isTemporary(String operand) {
        if (!isName(operand) || operand.charAt(0) != 't' || operand.length() < 2) {
            return false;
        }

        for (int i = 1; i < operand.length(); i++) {
            if (!Character.isDigit(operand.charAt(i))) {
                return false;
            }
        }

        return true;
    }

    public static long asLong(String operand) {
        return Long.parseLong(operand);
    }

    public static double asDouble(String operand) {
        return Double.parseDouble(operand);
    }

    /** The text inside a string literal, without the quotes. */
    public static String textOf(String stringLiteral) {
        return stringLiteral.substring(1, stringLiteral.length() - 1);
    }

    /** Wraps text back up as a string literal. */
    public static String quote(String text) {
        return '"' + text + '"';
    }

    /** A whole number written the way the rest of the compiler writes it. */
    public static String number(long value) {
        return Long.toString(value);
    }

    /** A float written so that 2.0 stays "2.0" rather than becoming "2". */
    public static String number(double value) {
        if (value == Math.rint(value) && !Double.isInfinite(value)) {
            return String.format("%.1f", value);
        }

        return Double.toString(value);
    }
}
