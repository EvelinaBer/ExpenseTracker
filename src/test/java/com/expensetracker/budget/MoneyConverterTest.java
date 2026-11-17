package com.expensetracker.budget;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class MoneyConverterTest {

    @Test
    void commaAndDotAreBothAccepted() {
        assertEquals(1250, MoneyConverter.eurosToCents("12,50"));
        assertEquals(1250, MoneyConverter.eurosToCents("12.50"));
        assertEquals(20000, MoneyConverter.eurosToCents("200"));
    }

    @Test
    void textThatIsNotANumber_isRejected() {
        assertThrows(InvalidDataException.class, () -> MoneyConverter.eurosToCents("abc"));
        assertThrows(InvalidDataException.class, () -> MoneyConverter.eurosToCents(""));
    }

    @Test
    void moreThanTwoDecimals_isRejected() {
        assertThrows(InvalidDataException.class, () -> MoneyConverter.eurosToCents("1.234"));
    }

    @Test
    void centsAreFormattedAsEuros() {
        assertEquals("170,00 €", MoneyConverter.format(17000));
        assertEquals("-50,05 €", MoneyConverter.format(-5005));
    }
}
