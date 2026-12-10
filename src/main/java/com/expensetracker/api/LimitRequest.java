package com.expensetracker.api;

import com.expensetracker.model.Category;

public record LimitRequest(Category category, String month, String limit) {
}
