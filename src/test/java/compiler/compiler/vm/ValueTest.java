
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

    @Test
    void twoIntsGiveAnInt() {
        assertEquals(Value.ofInt(7), Value.ofInt(3).add(Value.ofInt(4)));

        assertEquals(Value.ofInt(2), Value.ofInt(7).divide(Value.ofInt(3)),
                "integer division throws the remainder away");

        assertEquals(Value.ofInt(1), Value.ofInt(7).remainder(Value.ofInt(3)));
    }

    @Test
    void anyFloatMakesTheAnswerAFloat() {
        assertEquals(Value.ofFloat(5.5),
                Value.ofInt(2).add(Value.ofFloat(3.5)));

        assertEquals(Value.ofFloat(7.0),
                Value.ofFloat(3.5).multiply(Value.ofInt(2)));
    }

    @Test
    void plusJoinsTwoStrings() {
        assertEquals(Value.ofString("abc"),
                Value.ofString("ab").add(Value.ofString("c")));
    }

    @Test
    void negateAndNot() {
        assertEquals(Value.ofInt(-4), Value.ofInt(4).negate());

        assertEquals(Value.ofFloat(-1.5),
                Value.ofFloat(1.5).negate());

        assertEquals(Value.ofBool(false),
                Value.ofBool(true).not());
    }

}
