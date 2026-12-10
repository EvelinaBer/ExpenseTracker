package com.expensetracker.api;

import com.expensetracker.budget.CategoryBudgetStatus;
import com.expensetracker.service.MonthReport;

import java.util.List;

public record MonthReportResponse(
        String month,
        long totalIncomeCents,
        long totalExpenseCents,
        long balanceCents,
        List<CategoryBudgetStatus> categories,
        List<RecordResponse> records) {

    public static MonthReportResponse from(MonthReport report) {
        return new MonthReportResponse(
                report.month().toString(),
                report.summary().totalIncomeCents(),
                report.summary().totalExpenseCents(),
                report.summary().balanceCents(),
                report.categoryStatuses(),
                report.records().stream().map(RecordResponse::from).toList());
    }
}
