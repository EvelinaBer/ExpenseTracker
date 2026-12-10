package com.expensetracker.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "clients")
public class Client {

    public static final int DEFAULT_WARNING_THRESHOLD = 80;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    @Column(nullable = false)
    private int warningThresholdPercent = DEFAULT_WARNING_THRESHOLD;

    @Column(nullable = false)
    private boolean strictMode = false;

    protected Client() {

    }

    public Client(String name) {
        this.name = name;
    }

    public Client(String name, int warningThresholdPercent, boolean strictMode) {
        this.name = name;
        this.warningThresholdPercent = warningThresholdPercent;
        this.strictMode = strictMode;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public int getWarningThresholdPercent() {
        return warningThresholdPercent;
    }

    public boolean isStrictMode() {
        return strictMode;
    }

    public void updateSettings(int warningThresholdPercent, boolean strictMode) {
        this.warningThresholdPercent = warningThresholdPercent;
        this.strictMode = strictMode;
    }
}
