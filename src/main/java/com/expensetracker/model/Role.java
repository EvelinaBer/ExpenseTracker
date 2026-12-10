package com.expensetracker.model;

public enum Role {
    OWNER("Savininkas"),
    MEMBER("Narys");

    private final String label;

    Role(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
