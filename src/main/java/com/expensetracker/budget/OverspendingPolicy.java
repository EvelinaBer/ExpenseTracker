package com.expensetracker.budget;

import com.expensetracker.model.Category;

public interface OverspendingPolicy {

    void check(Category category, long alreadySpentCents, long newExpenseCents, Long limitCents);

    static OverspendingPolicy forSettings(BudgetSettings settings) {
        if (settings.strictMode()) {
            return new BlockingOverspendingPolicy();
        }
        return new WarnOnlyOverspendingPolicy();
    }
}
