package com.ecommerce.common.domain.model;

import com.ecommerce.common.domain.exception.ValidationException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class QuantityTest {

    @Test
    void shouldCreateQuantityWithValidValue() {
        Quantity quantity = Quantity.of(5);

        assertEquals(5, quantity.getValue());
    }

    @Test
    void shouldCreateZeroQuantity() {
        Quantity quantity = Quantity.of(0);

        assertEquals(0, quantity.getValue());
        assertTrue(quantity.isZero());
    }

    @Test
    void shouldReturnSameInstanceForZero() {
        assertSame(Quantity.ZERO, Quantity.of(0));
    }

    @Test
    void shouldReturnSameInstanceForOne() {
        assertSame(Quantity.ONE, Quantity.of(1));
    }

    @Test
    void shouldThrowOnNegativeQuantity() {
        assertThrows(ValidationException.class, () -> Quantity.of(-1));
    }

    @Test
    void shouldAddQuantities() {
        Quantity a = Quantity.of(3);
        Quantity b = Quantity.of(5);

        Quantity result = a.add(b);

        assertEquals(8, result.getValue());
    }

    @Test
    void shouldSubtractQuantities() {
        Quantity a = Quantity.of(10);
        Quantity b = Quantity.of(3);

        Quantity result = a.subtract(b);

        assertEquals(7, result.getValue());
    }

    @Test
    void shouldSubtractToZero() {
        Quantity a = Quantity.of(5);
        Quantity b = Quantity.of(5);

        Quantity result = a.subtract(b);

        assertEquals(0, result.getValue());
        assertTrue(result.isZero());
    }

    @Test
    void shouldThrowWhenSubtractingWouldResultInNegative() {
        Quantity a = Quantity.of(3);
        Quantity b = Quantity.of(5);

        assertThrows(ValidationException.class, () -> a.subtract(b));
    }

    @Test
    void shouldMultiply() {
        Quantity quantity = Quantity.of(4);

        Quantity result = quantity.multiply(3);

        assertEquals(12, result.getValue());
    }

    @Test
    void shouldDetectZero() {
        assertTrue(Quantity.ZERO.isZero());
        assertFalse(Quantity.ONE.isZero());
    }

    @Test
    void shouldCompareGreaterThan() {
        Quantity five = Quantity.of(5);
        Quantity three = Quantity.of(3);

        assertTrue(five.isGreaterThan(three));
        assertFalse(three.isGreaterThan(five));
        assertFalse(five.isGreaterThan(Quantity.of(5)));
    }

    @Test
    void shouldCompareGreaterThanOrEqual() {
        Quantity five = Quantity.of(5);
        Quantity three = Quantity.of(3);

        assertTrue(five.isGreaterThanOrEqual(three));
        assertTrue(five.isGreaterThanOrEqual(Quantity.of(5)));
        assertFalse(three.isGreaterThanOrEqual(five));
    }

    @Test
    void shouldCompareLessThan() {
        Quantity five = Quantity.of(5);
        Quantity three = Quantity.of(3);

        assertTrue(three.isLessThan(five));
        assertFalse(five.isLessThan(three));
        assertFalse(five.isLessThan(Quantity.of(5)));
    }

    @Test
    void shouldBeEqualForSameValue() {
        Quantity a = Quantity.of(5);
        Quantity b = Quantity.of(5);

        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    void shouldNotBeEqualForDifferentValues() {
        Quantity a = Quantity.of(5);
        Quantity b = Quantity.of(3);

        assertNotEquals(a, b);
    }

    @Test
    void shouldImplementComparable() {
        Quantity five = Quantity.of(5);
        Quantity three = Quantity.of(3);

        assertTrue(five.compareTo(three) > 0);
        assertTrue(three.compareTo(five) < 0);
        assertEquals(0, five.compareTo(Quantity.of(5)));
    }

    @Test
    void shouldReturnValueAsToString() {
        Quantity quantity = Quantity.of(42);

        assertEquals("42", quantity.toString());
    }
}
