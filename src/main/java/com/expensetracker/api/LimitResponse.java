package com.expensetracker.api;

import com.expensetracker.model.BudgetLimit;
import com.expensetracker.model.Category;

public record LimitResponse(Category category, String month, long limitCents) {

    public static LimitResponse from(BudgetLimit limit) {
        return new LimitResponse(limit.getCategory(), limit.getMonth().toString(), limit.getLimitCents());
    }
}
