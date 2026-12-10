package com.expensetracker.service;

import com.expensetracker.budget.CategoryBudgetStatus;
import com.expensetracker.budget.LimitStatus;
import com.expensetracker.budget.MonthlySummary;
import com.expensetracker.model.FinancialRecord;

import java.time.YearMonth;
import java.util.List;

public record MonthReport(
        YearMonth month,
        List<FinancialRecord> records,
        MonthlySummary summary,
        List<CategoryBudgetStatus> categoryStatuses) {

    public List<CategoryBudgetStatus> exceededCategories() {
        return categoryStatuses.stream()
                .filter(status -> status.status() == LimitStatus.EXCEEDED)
                .toList();
    }

    public List<CategoryBudgetStatus> warningCategories() {
        return categoryStatuses.stream()
                .filter(status -> status.status() == LimitStatus.WARNING)
                .toList();
    }
}
