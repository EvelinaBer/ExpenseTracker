package com.expensetracker.budget;

import com.expensetracker.model.Category;

public class LimitConflictException extends RuntimeException {

    public LimitConflictException(Category category, long exceededByCents) {
        super("Išlaida atmesta: kategorijos „" + category.getLabel() + "“ limitas būtų viršytas "
                + MoneyConverter.format(exceededByCents) + ". Įjungtas griežtas režimas.");
    }
}
