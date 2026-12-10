package com.expensetracker.budget;

import com.expensetracker.model.Category;
import com.expensetracker.model.RecordType;

import java.time.LocalDate;

public class RecordValidator {

    public void validateRecord(RecordType type, long amountCents, LocalDate date, Category category) {
        if (type == null) {
            throw new InvalidDataException("Pasirinkite įrašo tipą (pajamos arba išlaidos).");
        }
        if (amountCents <= 0) {
            throw new InvalidDataException("Suma turi būti didesnė už 0.");
        }
        if (date == null) {
            throw new InvalidDataException("Nurodykite galiojančią datą.");
        }
        if (category == null) {
            throw new InvalidDataException("Pasirinkite kategoriją.");
        }
    }

    public void validateLimit(Category category, long limitCents) {
        if (category == null) {
            throw new InvalidDataException("Pasirinkite kategoriją.");
        }
        if (limitCents <= 0) {
            throw new InvalidDataException("Limitas turi būti didesnis už 0.");
        }
    }

    public void validateSettings(int warningThresholdPercent) {
        if (warningThresholdPercent < 1 || warningThresholdPercent > 100) {
            throw new InvalidDataException("Įspėjimo riba turi būti nuo 1 iki 100 %.");
        }
    }
}
