package compiler.vm;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Phase 4 tests: runtime values and the arithmetic done on them.
 *
 * Owner: Baria Mahmood (0169)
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
        assertEquals(Value.ofFloat(5.5), Value.ofInt(2).add(Value.ofFloat(3.5)));
        assertEquals(Value.ofFloat(7.0), Value.ofFloat(3.5).multiply(Value.ofInt(2)));
    }

    @Test
    void plusJoinsTwoStrings() {
        assertEquals(Value.ofString("abc"), Value.ofString("ab").add(Value.ofString("c")));
    }

    @Test
    void negateAndNot() {
        assertEquals(Value.ofInt(-4), Value.ofInt(4).negate());
        assertEquals(Value.ofFloat(-1.5), Value.ofFloat(1.5).negate());
        assertEquals(Value.ofBool(false), Value.ofBool(true).not());
    }

    @Test
    void comparisonsGiveBools() {
        assertTrue(Value.ofInt(1).lessThan(Value.ofInt(2)).asBool());
        assertTrue(Value.ofInt(2).lessOrEqual(Value.ofInt(2)).asBool());
        assertTrue(Value.ofInt(3).greaterThan(Value.ofInt(2)).asBool());
        assertTrue(Value.ofInt(2).greaterOrEqual(Value.ofInt(2)).asBool());
        assertFalse(Value.ofInt(2).lessThan(Value.ofInt(2)).asBool());
    }

    @Test
    void anIntAndAFloatCompareByValue() {
        assertTrue(Value.ofInt(2).equalTo(Value.ofFloat(2.0)).asBool());
        assertTrue(Value.ofInt(1).lessThan(Value.ofFloat(1.5)).asBool());
    }

    @Test
    void equalityWorksForStringsAndBools() {
        assertTrue(Value.ofString("a").equalTo(Value.ofString("a")).asBool());
        assertTrue(Value.ofString("a").notEqualTo(Value.ofString("b")).asBool());
        assertTrue(Value.ofBool(true).equalTo(Value.ofBool(true)).asBool());
    }

    @Test
    void valuesOfDifferentKindsAreNotEqual() {
        assertFalse(Value.ofString("1").equalTo(Value.ofInt(1)).asBool());
    }

    @Test
    void dividingByZeroIsARuntimeError() {
        VmException error = assertThrows(VmException.class,
                () -> Value.ofInt(1).divide(Value.ofInt(0)));
        assertEquals("divide by zero", error.getMessage());
        assertThrows(VmException.class, () -> Value.ofInt(1).remainder(Value.ofInt(0)));
    }

    @Test
    void usingTheWrongKindIsARuntimeError() {
        assertThrows(VmException.class, () -> Value.ofString("a").subtract(Value.ofInt(1)));
        assertThrows(VmException.class, () -> Value.ofBool(true).asInt());
        assertThrows(VmException.class, () -> Value.ofInt(1).asBool());
        assertThrows(VmException.class, () -> Value.ofString("a").lessThan(Value.ofString("b")));
    }

    @Test
    void printingLooksRight() {
        assertEquals("42", Value.ofInt(42).toString());
        assertEquals("2.5", Value.ofFloat(2.5).toString());
        assertEquals("2.0", Value.ofFloat(2.0).toString(), "a whole float keeps its .0");
        assertEquals("hello", Value.ofString("hello").toString(), "no quotes when printed");
        assertEquals("true", Value.ofBool(true).toString());
    }

    @Test
    void trueAndFalseAreSharedInstances() {
        assertEquals(Value.TRUE, Value.ofBool(true));
        assertEquals(Value.FALSE, Value.ofBool(false));
    }
}
