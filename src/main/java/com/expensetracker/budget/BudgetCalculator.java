package com.expensetracker.budget;

import com.expensetracker.model.Category;
import com.expensetracker.model.FinancialRecord;
import com.expensetracker.model.RecordType;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public class BudgetCalculator {

    public MonthlySummary calculateMonthlySummary(List<FinancialRecord> monthRecords) {
        long income = 0;
        long expenses = 0;

        for (FinancialRecord record : monthRecords) {
            if (record.getType() == RecordType.INCOME) {
                income += record.getAmountCents();
            } else {
                expenses += record.getAmountCents();
            }
        }

        return new MonthlySummary(income, expenses, income - expenses);
    }

    public Map<Category, Long> sumExpensesByCategory(List<FinancialRecord> monthRecords) {
        Map<Category, Long> totals = new EnumMap<>(Category.class);

        for (FinancialRecord record : monthRecords) {
            if (record.getType() == RecordType.EXPENSE) {
                totals.merge(record.getCategory(), record.getAmountCents(), Long::sum);
            }
        }

        return totals;
    }

    public CategoryBudgetStatus evaluateCategory(Category category, long spentCents, Long limitCents,
                                                 int warningThresholdPercent) {
        if (limitCents == null) {
            return new CategoryBudgetStatus(category, spentCents, null, 0, 0, null, LimitStatus.NO_LIMIT);
        }
        if (limitCents <= 0) {
            throw new InvalidDataException("Limitas turi būti didesnis už 0.");
        }

        double usedPercent = Math.round(spentCents * 10000.0 / limitCents) / 100.0;

        LimitStatus status;
        if (spentCents > limitCents) {
            status = LimitStatus.EXCEEDED;
        } else if (spentCents == limitCents) {
            status = LimitStatus.REACHED;
        } else if (usedPercent >= warningThresholdPercent) {
            status = LimitStatus.WARNING;
        } else {
            status = LimitStatus.WITHIN_LIMIT;
        }

        long remaining = Math.max(limitCents - spentCents, 0);
        long exceededBy = Math.max(spentCents - limitCents, 0);

        return new CategoryBudgetStatus(category, spentCents, limitCents, remaining, exceededBy, usedPercent, status);
    }

    public List<CategoryBudgetStatus> evaluateCategories(List<FinancialRecord> monthRecords, Map<Category, Long> limits,
                                                         int warningThresholdPercent) {
        Map<Category, Long> expenses = sumExpensesByCategory(monthRecords);
        List<CategoryBudgetStatus> result = new ArrayList<>();

        for (Category category : Category.values()) {
            if (expenses.containsKey(category) || limits.containsKey(category)) {
                long spent = expenses.getOrDefault(category, 0L);
                result.add(evaluateCategory(category, spent, limits.get(category), warningThresholdPercent));
            }
        }

        return result;
    }
}
