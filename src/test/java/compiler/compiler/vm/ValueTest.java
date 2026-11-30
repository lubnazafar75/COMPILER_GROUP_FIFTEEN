
package compiler.vm;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Phase 4 tests: runtime values and the arithmetic done on them.
 *
 */
class ValueTest {

    @Test
    void aValueRemembersItsKind() {
        assertEquals(Value.Kind.INT, Value.ofInt(3).kind());
        assertEquals(Value.Kind.FLOAT, Value.ofFloat(3.5).kind());
        assertEquals(Value.Kind.STRING, Value.ofString("hi").kind());
        assertEquals(Value.Kind.BOOL, Value.ofBool(true).kind());
    }

    @Test
    void onlyNumbersAreNumeric() {
        assertTrue(Value.ofInt(1).isNumeric());
        assertTrue(Value.ofFloat(1.5).isNumeric());
        assertFalse(Value.ofString("1").isNumeric());
        assertFalse(Value.ofBool(true).isNumeric());
    }
}
