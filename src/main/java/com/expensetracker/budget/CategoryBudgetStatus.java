package com.expensetracker.budget;

import com.expensetracker.model.Category;

public record CategoryBudgetStatus(
        Category category,
        long spentCents,
        Long limitCents,
        long remainingCents,
        long exceededByCents,
        Double usedPercent,
        LimitStatus status) {
}
