package com.expensetracker.budget;

import com.expensetracker.model.Category;
import com.expensetracker.model.RecordType;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class RecordValidatorTest {

    private static final LocalDate DATE = LocalDate.of(2026, 11, 10);

    private final RecordValidator validator = new RecordValidator();

    @Test
    void validRecord_isAccepted() {
        assertDoesNotThrow(() -> validator.validateRecord(RecordType.EXPENSE, 5000, DATE, Category.FOOD));
    }

    @Test
    void negativeAmount_isRejectedWithMessage() {
        InvalidDataException e = assertThrows(InvalidDataException.class,
                () -> validator.validateRecord(RecordType.EXPENSE, -2000, DATE, Category.FOOD));

        assertEquals("Suma turi būti didesnė už 0.", e.getMessage());
    }

    @Test
    void zeroAmount_isRejected() {
        assertThrows(InvalidDataException.class,
                () -> validator.validateRecord(RecordType.EXPENSE, 0, DATE, Category.FOOD));
    }

    @Test
    void missingDate_isRejected() {
        assertThrows(InvalidDataException.class,
                () -> validator.validateRecord(RecordType.EXPENSE, 5000, null, Category.FOOD));
    }

    @Test
    void missingCategory_isRejected() {
        assertThrows(InvalidDataException.class,
                () -> validator.validateRecord(RecordType.EXPENSE, 5000, DATE, null));
    }

    @Test
    void warningThresholdOutsideRange_isRejected() {
        assertThrows(InvalidDataException.class, () -> validator.validateSettings(0));
        assertThrows(InvalidDataException.class, () -> validator.validateSettings(101));
        assertDoesNotThrow(() -> validator.validateSettings(80));
    }
}
