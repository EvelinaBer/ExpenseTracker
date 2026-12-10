package com.expensetracker.budget;

import com.expensetracker.model.Category;

public class BlockingOverspendingPolicy implements OverspendingPolicy {

    @Override
    public void check(Category category, long alreadySpentCents, long newExpenseCents, Long limitCents) {
        if (limitCents == null) {
            return;
        }
        long totalAfter = alreadySpentCents + newExpenseCents;
        if (totalAfter > limitCents) {
            throw new LimitConflictException(category, totalAfter - limitCents);
        }
    }
}
