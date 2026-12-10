package com.expensetracker.budget;

import com.expensetracker.model.Category;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;

class OverspendingPolicyTest {

    private final OverspendingPolicy warnOnly = new WarnOnlyOverspendingPolicy();
    private final OverspendingPolicy blocking = new BlockingOverspendingPolicy();

    @Test
    void settingsChooseTheRightPolicy() {
        assertInstanceOf(WarnOnlyOverspendingPolicy.class, OverspendingPolicy.forSettings(new BudgetSettings(80, false)));
        assertInstanceOf(BlockingOverspendingPolicy.class, OverspendingPolicy.forSettings(new BudgetSettings(80, true)));
    }

    @Test
    void warnOnly_allowsExpenseOverLimit() {
        assertDoesNotThrow(() -> warnOnly.check(Category.FOOD, 17000, 5000, 20000L));
    }

    @Test
    void blocking_rejectsExpenseOverLimit_andSaysByHowMuch() {
        LimitConflictException e = assertThrows(LimitConflictException.class,
                () -> blocking.check(Category.FOOD, 17000, 5000, 20000L));

        assertEquals("Išlaida atmesta: kategorijos „Maistas“ limitas būtų viršytas 20,00 €. Įjungtas griežtas režimas.",
                e.getMessage());
    }

    @Test
    void blocking_allowsExpenseThatExactlyReachesLimit() {
        assertDoesNotThrow(() -> blocking.check(Category.FOOD, 17000, 3000, 20000L));
    }

    @Test
    void blocking_allowsAnythingWhenCategoryHasNoLimit() {
        assertDoesNotThrow(() -> blocking.check(Category.FOOD, 100000, 5000, null));
    }
}
