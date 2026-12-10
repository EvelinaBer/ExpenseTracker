package com.expensetracker.budget;

import com.expensetracker.model.Category;

public class WarnOnlyOverspendingPolicy implements OverspendingPolicy {

    @Override
    public void check(Category category, long alreadySpentCents, long newExpenseCents, Long limitCents) {
    }
}
