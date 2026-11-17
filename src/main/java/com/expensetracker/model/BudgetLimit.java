package com.expensetracker.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.time.YearMonth;

@Entity
@Table(name = "budget_limits",
        uniqueConstraints = @UniqueConstraint(columnNames = {"client_id", "category", "budget_year", "budget_month"}))
public class BudgetLimit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "client_id", nullable = false)
    private Client client;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Category category;

    @Column(name = "budget_year", nullable = false)
    private int budgetYear;

    @Column(name = "budget_month", nullable = false)
    private int budgetMonth;

    @Column(nullable = false)
    private long limitCents;

    protected BudgetLimit() {
    }

    public BudgetLimit(Client client, Category category, YearMonth month, long limitCents) {
        this.client = client;
        this.category = category;
        this.budgetYear = month.getYear();
        this.budgetMonth = month.getMonthValue();
        this.limitCents = limitCents;
    }

    public Long getId() {
        return id;
    }

    public Client getClient() {
        return client;
    }

    public Category getCategory() {
        return category;
    }

    public YearMonth getMonth() {
        return YearMonth.of(budgetYear, budgetMonth);
    }

    public long getLimitCents() {
        return limitCents;
    }

    public void setLimitCents(long limitCents) {
        this.limitCents = limitCents;
    }
}
