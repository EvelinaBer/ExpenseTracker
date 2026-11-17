package com.expensetracker.model;

public enum RecordType {
    INCOME("Pajamos"),
    EXPENSE("Išlaidos");

    private final String label;

    RecordType(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
