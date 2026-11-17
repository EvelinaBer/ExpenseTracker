package com.expensetracker.budget;

import java.math.BigDecimal;

public final class MoneyConverter {

    private MoneyConverter() {

    }

    public static long eurosToCents(String text) {
        if (text == null || text.isBlank()) {
            throw new InvalidDataException("Įveskite sumą.");
        }
        String normalized = text.trim().replace(',', '.');

        BigDecimal euros;
        try {
            euros = new BigDecimal(normalized);
        } catch (NumberFormatException e) {
            throw new InvalidDataException("Suma turi būti skaičius, pvz., 12.50.");
        }

        if (euros.scale() > 2) {
            throw new InvalidDataException("Suma gali turėti ne daugiau kaip 2 skaitmenis po kablelio.");
        }

        try {
            return euros.movePointRight(2).longValueExact();
        } catch (ArithmeticException e) {
            throw new InvalidDataException("Suma per didelė.");
        }
    }

    public static String format(long cents) {
        String sign = cents < 0 ? "-" : "";
        long abs = Math.abs(cents);
        return String.format("%s%d,%02d €", sign, abs / 100, abs % 100);
    }

    public static String toPlainText(long cents) {
        String sign = cents < 0 ? "-" : "";
        long abs = Math.abs(cents);
        return String.format("%s%d.%02d", sign, abs / 100, abs % 100);
    }
}
