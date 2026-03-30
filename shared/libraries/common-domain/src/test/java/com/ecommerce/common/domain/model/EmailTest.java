package com.ecommerce.common.domain.model;

import com.ecommerce.common.domain.exception.ValidationException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

class EmailTest {

    @Test
    void shouldCreateEmailWithValidAddress() {
        Email email = Email.of("user@example.com");

        assertEquals("user@example.com", email.getValue());
    }

    @Test
    void shouldNormalizeEmailToLowerCase() {
        Email email = Email.of("User@Example.COM");

        assertEquals("user@example.com", email.getValue());
    }

    @Test
    void shouldTrimWhitespace() {
        Email email = Email.of("  user@example.com  ");

        assertEquals("user@example.com", email.getValue());
    }

    @Test
    void shouldThrowOnNullEmail() {
        assertThrows(NullPointerException.class, () -> Email.of(null));
    }

    @Test
    void shouldThrowOnBlankEmail() {
        assertThrows(ValidationException.class, () -> Email.of("   "));
    }

    @ParameterizedTest
    @ValueSource(strings = {
        "invalid",
        "missing-at-sign.com",
        "@no-local-part.com",
        "user@",
        "user@.com",
        "user@com",
        "user space@example.com"
    })
    void shouldThrowOnInvalidEmailFormats(String invalidEmail) {
        assertThrows(ValidationException.class, () -> Email.of(invalidEmail));
    }

    @ParameterizedTest
    @ValueSource(strings = {
        "user@example.com",
        "first.last@example.com",
        "user+tag@example.com",
        "user123@subdomain.example.com",
        "user@example.co.uk"
    })
    void shouldAcceptValidEmailFormats(String validEmail) {
        assertDoesNotThrow(() -> Email.of(validEmail));
    }

    @Test
    void shouldReturnLocalPart() {
        Email email = Email.of("user@example.com");

        assertEquals("user", email.getLocalPart());
    }

    @Test
    void shouldReturnDomain() {
        Email email = Email.of("user@example.com");

        assertEquals("example.com", email.getDomain());
    }

    @Test
    void shouldBeEqualForSameEmailAddress() {
        Email a = Email.of("user@example.com");
        Email b = Email.of("user@example.com");

        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    void shouldBeEqualCaseInsensitive() {
        Email a = Email.of("User@Example.COM");
        Email b = Email.of("user@example.com");

        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    void shouldNotBeEqualForDifferentEmails() {
        Email a = Email.of("user1@example.com");
        Email b = Email.of("user2@example.com");

        assertNotEquals(a, b);
    }

    @Test
    void shouldReturnValueAsToString() {
        Email email = Email.of("user@example.com");

        assertEquals("user@example.com", email.toString());
    }
}
