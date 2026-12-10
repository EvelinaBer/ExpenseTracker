package com.expensetracker.budget;

public enum LimitStatus {
    NO_LIMIT("Limitas nenustatytas"),
    WITHIN_LIMIT("Neviršytas"),
    WARNING("Artėja prie limito"),
    REACHED("Pasiektas, bet neviršytas"),
    EXCEEDED("Viršytas");

    private final String label;

    LimitStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
