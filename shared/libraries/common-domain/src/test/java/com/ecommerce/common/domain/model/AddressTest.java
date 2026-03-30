package com.ecommerce.common.domain.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AddressTest {

    @Test
    void shouldCreateAddressWithAllFields() {
        Address address = Address.of("123 Main St", "Springfield", "IL", "62701", "US");

        assertEquals("123 Main St", address.getStreet());
        assertEquals("Springfield", address.getCity());
        assertEquals("IL", address.getState());
        assertEquals("62701", address.getPostalCode());
        assertEquals("US", address.getCountry());
    }

    @Test
    void shouldCreateAddressWithNullState() {
        Address address = Address.of("123 Main St", "London", null, "SW1A 1AA", "UK");

        assertNull(address.getState());
    }

    @Test
    void shouldThrowWhenStreetIsNull() {
        assertThrows(NullPointerException.class,
            () -> Address.of(null, "City", "State", "12345", "US"));
    }

    @Test
    void shouldThrowWhenCityIsNull() {
        assertThrows(NullPointerException.class,
            () -> Address.of("Street", null, "State", "12345", "US"));
    }

    @Test
    void shouldThrowWhenPostalCodeIsNull() {
        assertThrows(NullPointerException.class,
            () -> Address.of("Street", "City", "State", null, "US"));
    }

    @Test
    void shouldThrowWhenCountryIsNull() {
        assertThrows(NullPointerException.class,
            () -> Address.of("Street", "City", "State", "12345", null));
    }

    @Test
    void shouldReturnFullAddressWithState() {
        Address address = Address.of("123 Main St", "Springfield", "IL", "62701", "US");

        String fullAddress = address.getFullAddress();

        assertEquals("123 Main St, Springfield, IL 62701, US", fullAddress);
    }

    @Test
    void shouldReturnFullAddressWithoutState() {
        Address address = Address.of("123 Main St", "London", null, "SW1A 1AA", "UK");

        String fullAddress = address.getFullAddress();

        assertEquals("123 Main St, London SW1A 1AA, UK", fullAddress);
    }

    @Test
    void shouldReturnFullAddressWithBlankState() {
        Address address = Address.of("123 Main St", "London", "  ", "SW1A 1AA", "UK");

        String fullAddress = address.getFullAddress();

        assertEquals("123 Main St, London SW1A 1AA, UK", fullAddress);
    }

    @Test
    void shouldBeEqualForSameFields() {
        Address a = Address.of("123 Main St", "Springfield", "IL", "62701", "US");
        Address b = Address.of("123 Main St", "Springfield", "IL", "62701", "US");

        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    void shouldNotBeEqualForDifferentStreet() {
        Address a = Address.of("123 Main St", "Springfield", "IL", "62701", "US");
        Address b = Address.of("456 Oak Ave", "Springfield", "IL", "62701", "US");

        assertNotEquals(a, b);
    }

    @Test
    void shouldNotBeEqualForDifferentCity() {
        Address a = Address.of("123 Main St", "Springfield", "IL", "62701", "US");
        Address b = Address.of("123 Main St", "Chicago", "IL", "62701", "US");

        assertNotEquals(a, b);
    }

    @Test
    void shouldNotBeEqualForDifferentCountry() {
        Address a = Address.of("123 Main St", "Springfield", "IL", "62701", "US");
        Address b = Address.of("123 Main St", "Springfield", "IL", "62701", "CA");

        assertNotEquals(a, b);
    }

    @Test
    void shouldReturnFullAddressAsToString() {
        Address address = Address.of("123 Main St", "Springfield", "IL", "62701", "US");

        assertEquals(address.getFullAddress(), address.toString());
    }

    @Test
    void shouldNotEqualNull() {
        Address address = Address.of("123 Main St", "Springfield", "IL", "62701", "US");

        assertNotEquals(null, address);
    }

    @Test
    void shouldEqualItself() {
        Address address = Address.of("123 Main St", "Springfield", "IL", "62701", "US");

        assertEquals(address, address);
    }
}
