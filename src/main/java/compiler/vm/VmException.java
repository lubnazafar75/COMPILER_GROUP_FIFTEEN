package compiler.vm;
/**
 * A mistake that only shows up while the program is RUNNING, such as
 * dividing by zero, or reading a variable nothing was ever stored in.
 *
 * Phases 1 to 3 cannot catch these. The checker knows that  a / b  has
 * two int operands, but it cannot know that b will be zero.
 *
 *
 */
public final class VmException extends RuntimeException {
    private static final long serialVersionUID = 1L;
    public VmException(String message) {
        super(message, null, false, false);
    }
}
