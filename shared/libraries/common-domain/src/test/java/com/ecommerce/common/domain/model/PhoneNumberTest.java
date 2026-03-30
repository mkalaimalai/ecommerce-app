package com.ecommerce.common.domain.model;

import com.ecommerce.common.domain.exception.ValidationException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

class PhoneNumberTest {

    @Test
    void shouldCreatePhoneNumberWithValidNumber() {
        PhoneNumber phone = PhoneNumber.of("+12025551234");

        assertEquals("+12025551234", phone.getValue());
    }

    @Test
    void shouldCreatePhoneNumberWithoutPlus() {
        PhoneNumber phone = PhoneNumber.of("12025551234");

        assertEquals("12025551234", phone.getValue());
    }

    @ParameterizedTest
    @ValueSource(strings = {
        "+12025551234",
        "12025551234",
        "+442071234567",
        "+919876543210"
    })
    void shouldAcceptValidPhoneNumbers(String validPhone) {
        assertDoesNotThrow(() -> PhoneNumber.of(validPhone));
    }

    @Test
    void shouldNormalizeByRemovingSpacesAndDashes() {
        PhoneNumber phone = PhoneNumber.of("+1 (202) 555-1234");

        assertEquals("+12025551234", phone.getValue());
    }

    @Test
    void shouldNormalizeByRemovingDotsAndParentheses() {
        PhoneNumber phone = PhoneNumber.of("202.555.1234");

        assertEquals("2025551234", phone.getValue());
    }

    @Test
    void shouldThrowOnNullPhoneNumber() {
        assertThrows(NullPointerException.class, () -> PhoneNumber.of(null));
    }

    @ParameterizedTest
    @ValueSource(strings = {
        "abc",
        "123",
        "+0123456789"
    })
    void shouldThrowOnInvalidPhoneNumbers(String invalidPhone) {
        assertThrows(ValidationException.class, () -> PhoneNumber.of(invalidPhone));
    }

    @Test
    void shouldFormatTenDigitNumber() {
        PhoneNumber phone = PhoneNumber.of("2025551234");

        assertEquals("(202) 555-1234", phone.getFormatted());
    }

    @Test
    void shouldReturnUnformattedForNonTenDigitNumber() {
        PhoneNumber phone = PhoneNumber.of("+12025551234");

        assertEquals("+12025551234", phone.getFormatted());
    }

    @Test
    void shouldBeEqualForSameNumber() {
        PhoneNumber a = PhoneNumber.of("+12025551234");
        PhoneNumber b = PhoneNumber.of("+12025551234");

        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    void shouldBeEqualAfterNormalization() {
        PhoneNumber a = PhoneNumber.of("+1 (202) 555-1234");
        PhoneNumber b = PhoneNumber.of("+12025551234");

        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    void shouldNotBeEqualForDifferentNumbers() {
        PhoneNumber a = PhoneNumber.of("+12025551234");
        PhoneNumber b = PhoneNumber.of("+12025555678");

        assertNotEquals(a, b);
    }

    @Test
    void shouldReturnValueAsToString() {
        PhoneNumber phone = PhoneNumber.of("+12025551234");

        assertEquals("+12025551234", phone.toString());
    }
}
