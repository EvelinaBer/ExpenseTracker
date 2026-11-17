package com.expensetracker.model;

public enum Category {
    SALARY("Atlyginimas"),
    FOOD("Maistas"),
    TRANSPORT("Transportas"),
    HOUSING("Būstas"),
    ENTERTAINMENT("Pramogos"),
    HEALTH("Sveikata"),
    OTHER("Kita");

    private final String label;

    Category(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
