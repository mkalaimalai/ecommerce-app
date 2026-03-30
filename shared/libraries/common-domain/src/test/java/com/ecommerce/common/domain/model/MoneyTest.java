package com.ecommerce.common.domain.model;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Currency;

import static org.junit.jupiter.api.Assertions.*;

class MoneyTest {

    private static final Currency USD = Currency.getInstance("USD");
    private static final Currency EUR = Currency.getInstance("EUR");

    @Test
    void shouldCreateMoneyWithValidAmountAndCurrency() {
        Money money = Money.of(new BigDecimal("10.50"), USD);

        assertEquals(new BigDecimal("10.50"), money.getAmount());
        assertEquals(USD, money.getCurrency());
    }

    @Test
    void shouldCreateMoneyFromDouble() {
        Money money = Money.of(10.50, USD);

        assertEquals(0, new BigDecimal("10.50").compareTo(money.getAmount()));
        assertEquals(USD, money.getCurrency());
    }

    @Test
    void shouldCreateMoneyFromString() {
        Money money = Money.of("10.50", USD);

        assertEquals(new BigDecimal("10.50"), money.getAmount());
        assertEquals(USD, money.getCurrency());
    }

    @Test
    void shouldFailCreationWithNullAmount() {
        assertThrows(NullPointerException.class, () -> Money.of((BigDecimal) null, USD));
    }

    @Test
    void shouldFailCreationWithNullCurrency() {
        assertThrows(NullPointerException.class, () -> Money.of(BigDecimal.TEN, null));
    }

    @Test
    void shouldAddMoneyWithSameCurrency() {
        Money a = Money.of(new BigDecimal("10.00"), USD);
        Money b = Money.of(new BigDecimal("5.50"), USD);

        Money result = a.add(b);

        assertEquals(new BigDecimal("15.50"), result.getAmount());
        assertEquals(USD, result.getCurrency());
    }

    @Test
    void shouldThrowWhenAddingDifferentCurrencies() {
        Money usd = Money.of(BigDecimal.TEN, USD);
        Money eur = Money.of(BigDecimal.TEN, EUR);

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> usd.add(eur));
        assertTrue(ex.getMessage().contains("Currency mismatch"));
    }

    @Test
    void shouldSubtractMoneyWithSameCurrency() {
        Money a = Money.of(new BigDecimal("10.00"), USD);
        Money b = Money.of(new BigDecimal("3.50"), USD);

        Money result = a.subtract(b);

        assertEquals(new BigDecimal("6.50"), result.getAmount());
    }

    @Test
    void shouldThrowWhenSubtractingDifferentCurrencies() {
        Money usd = Money.of(BigDecimal.TEN, USD);
        Money eur = Money.of(BigDecimal.ONE, EUR);

        assertThrows(IllegalArgumentException.class, () -> usd.subtract(eur));
    }

    @Test
    void shouldMultiplyByInt() {
        Money money = Money.of(new BigDecimal("5.00"), USD);

        Money result = money.multiply(3);

        assertEquals(new BigDecimal("15.00"), result.getAmount());
    }

    @Test
    void shouldMultiplyByBigDecimal() {
        Money money = Money.of(new BigDecimal("10.00"), USD);

        Money result = money.multiply(new BigDecimal("1.5"));

        assertEquals(new BigDecimal("15.00"), result.getAmount());
    }

    @Test
    void shouldCalculatePercentage() {
        Money money = Money.of(new BigDecimal("200.00"), USD);

        Money result = money.percentage(new BigDecimal("15"));

        assertEquals(new BigDecimal("30.00"), result.getAmount());
    }

    @Test
    void shouldDetectPositiveAmount() {
        assertTrue(Money.of(BigDecimal.TEN, USD).isPositive());
        assertFalse(Money.of(BigDecimal.ZERO, USD).isPositive());
    }

    @Test
    void shouldDetectNegativeAmount() {
        Money money = Money.of(new BigDecimal("5.00"), USD).subtract(Money.of(new BigDecimal("10.00"), USD));
        assertTrue(money.isNegative());
        assertFalse(Money.of(BigDecimal.TEN, USD).isNegative());
    }

    @Test
    void shouldDetectZeroAmount() {
        assertTrue(Money.of(BigDecimal.ZERO, USD).isZero());
        assertFalse(Money.of(BigDecimal.TEN, USD).isZero());
    }

    @Test
    void shouldCompareGreaterThan() {
        Money ten = Money.of(BigDecimal.TEN, USD);
        Money five = Money.of(new BigDecimal("5.00"), USD);

        assertTrue(ten.isGreaterThan(five));
        assertFalse(five.isGreaterThan(ten));
        assertFalse(ten.isGreaterThan(ten));
    }

    @Test
    void shouldCompareGreaterThanOrEqual() {
        Money ten = Money.of(BigDecimal.TEN, USD);
        Money anotherTen = Money.of(BigDecimal.TEN, USD);
        Money five = Money.of(new BigDecimal("5.00"), USD);

        assertTrue(ten.isGreaterThanOrEqual(five));
        assertTrue(ten.isGreaterThanOrEqual(anotherTen));
        assertFalse(five.isGreaterThanOrEqual(ten));
    }

    @Test
    void shouldCompareLessThan() {
        Money ten = Money.of(BigDecimal.TEN, USD);
        Money five = Money.of(new BigDecimal("5.00"), USD);

        assertTrue(five.isLessThan(ten));
        assertFalse(ten.isLessThan(five));
        assertFalse(ten.isLessThan(ten));
    }

    @Test
    void shouldCompareLessThanOrEqual() {
        Money ten = Money.of(BigDecimal.TEN, USD);
        Money anotherTen = Money.of(BigDecimal.TEN, USD);
        Money five = Money.of(new BigDecimal("5.00"), USD);

        assertTrue(five.isLessThanOrEqual(ten));
        assertTrue(ten.isLessThanOrEqual(anotherTen));
        assertFalse(ten.isLessThanOrEqual(five));
    }

    @Test
    void shouldThrowWhenComparingDifferentCurrencies() {
        Money usd = Money.of(BigDecimal.TEN, USD);
        Money eur = Money.of(BigDecimal.TEN, EUR);

        assertThrows(IllegalArgumentException.class, () -> usd.isGreaterThan(eur));
        assertThrows(IllegalArgumentException.class, () -> usd.isLessThan(eur));
    }

    @Test
    void shouldBeEqualForSameAmountAndCurrency() {
        Money a = Money.of(new BigDecimal("10.00"), USD);
        Money b = Money.of(new BigDecimal("10.00"), USD);

        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    void shouldNotBeEqualForDifferentAmounts() {
        Money a = Money.of(new BigDecimal("10.00"), USD);
        Money b = Money.of(new BigDecimal("20.00"), USD);

        assertNotEquals(a, b);
    }

    @Test
    void shouldNotBeEqualForDifferentCurrencies() {
        Money a = Money.of(BigDecimal.TEN, USD);
        Money b = Money.of(BigDecimal.TEN, EUR);

        assertNotEquals(a, b);
    }

    @Test
    void shouldCreateZeroMoney() {
        Money zero = Money.zero(USD);

        assertTrue(zero.isZero());
        assertEquals(USD, zero.getCurrency());
    }

    @Test
    void shouldHaveZeroUsdConstant() {
        assertTrue(Money.ZERO_USD.isZero());
        assertEquals(USD, Money.ZERO_USD.getCurrency());
    }

    @Test
    void shouldImplementComparable() {
        Money ten = Money.of(BigDecimal.TEN, USD);
        Money five = Money.of(new BigDecimal("5.00"), USD);

        assertTrue(ten.compareTo(five) > 0);
        assertTrue(five.compareTo(ten) < 0);
        assertEquals(0, ten.compareTo(Money.of(BigDecimal.TEN, USD)));
    }

    @Test
    void shouldFormatToString() {
        Money money = Money.of(new BigDecimal("10.50"), USD);
        String result = money.toString();

        assertNotNull(result);
        assertTrue(result.contains("10.50"));
    }

    @Test
    void shouldRoundToCorrectScale() {
        Money money = Money.of(new BigDecimal("10.555"), USD);

        assertEquals(2, money.getAmount().scale());
    }
}
