package com.expensetracker.budget;

import com.expensetracker.model.Category;
import com.expensetracker.model.FinancialRecord;
import com.expensetracker.model.RecordType;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class BudgetCalculatorTest {

    private static final LocalDate DATE = LocalDate.of(2026, 11, 10);
    private static final int THRESHOLD_90 = 90;

    private final BudgetCalculator calculator = new BudgetCalculator();

    private FinancialRecord expense(long cents, Category category) {
        return new FinancialRecord(RecordType.EXPENSE, cents, DATE, category);
    }

    private FinancialRecord income(long cents) {
        return new FinancialRecord(RecordType.INCOME, cents, DATE, Category.SALARY);
    }

    @Test
    void normalCase_foodLimit200_expenses50and120_used85Percent() {
        List<FinancialRecord> records = List.of(expense(5000, Category.FOOD), expense(12000, Category.FOOD));

        CategoryBudgetStatus food = calculator.evaluateCategories(records, Map.of(Category.FOOD, 20000L), THRESHOLD_90).get(0);

        assertEquals(17000, food.spentCents());
        assertEquals(3000, food.remainingCents());
        assertEquals(85.0, food.usedPercent());
        assertEquals(LimitStatus.WITHIN_LIMIT, food.status());
    }

    @Test
    void boundaryCase_expensesEqualLimit_limitReachedButNotExceeded() {
        CategoryBudgetStatus food = calculator.evaluateCategory(Category.FOOD, 20000, 20000L, THRESHOLD_90);

        assertEquals(100.0, food.usedPercent());
        assertEquals(0, food.remainingCents());
        assertEquals(0, food.exceededByCents());
        assertEquals(LimitStatus.REACHED, food.status());
    }

    @Test
    void limitExceeded_expenses220_limit200_exceededBy20() {
        CategoryBudgetStatus food = calculator.evaluateCategory(Category.FOOD, 22000, 20000L, THRESHOLD_90);

        assertEquals(110.0, food.usedPercent());
        assertEquals(2000, food.exceededByCents());
        assertEquals(0, food.remainingCents());
        assertEquals(LimitStatus.EXCEEDED, food.status());
    }

    @Test
    void noLimit_percentIsNotCalculated() {
        CategoryBudgetStatus food = calculator.evaluateCategory(Category.FOOD, 5000, null, THRESHOLD_90);

        assertNull(food.usedPercent());
        assertEquals(LimitStatus.NO_LIMIT, food.status());
    }

    @Test
    void zeroLimit_isRejected() {
        assertThrows(InvalidDataException.class,
                () -> calculator.evaluateCategory(Category.FOOD, 5000, 0L, THRESHOLD_90));
    }

    @Test
    void monthlyBalance_income1000_expenses350_balance650() {
        List<FinancialRecord> records = List.of(
                income(100000), expense(20000, Category.FOOD), expense(15000, Category.TRANSPORT));

        MonthlySummary summary = calculator.calculateMonthlySummary(records);

        assertEquals(100000, summary.totalIncomeCents());
        assertEquals(35000, summary.totalExpenseCents());
        assertEquals(65000, summary.balanceCents());
    }

    @Test
    void emptyMonth_everythingIsZero() {
        MonthlySummary summary = calculator.calculateMonthlySummary(List.of());

        assertEquals(0, summary.totalIncomeCents());
        assertEquals(0, summary.totalExpenseCents());
        assertEquals(0, summary.balanceCents());
    }

    @Test
    void incomeIsNotCountedAsCategoryExpense() {
        List<FinancialRecord> records = List.of(income(100000), expense(5000, Category.FOOD));

        Map<Category, Long> totals = calculator.sumExpensesByCategory(records);

        assertEquals(Map.of(Category.FOOD, 5000L), totals);
    }

    @Test
    void clientThreshold80_spent85Percent_warning() {
        CategoryBudgetStatus food = calculator.evaluateCategory(Category.FOOD, 17000, 20000L, 80);

        assertEquals(LimitStatus.WARNING, food.status());
        assertEquals(3000, food.remainingCents());
    }

    @Test
    void sameSpending_differentClientThreshold_differentStatus() {
        CategoryBudgetStatus clientA = calculator.evaluateCategory(Category.FOOD, 17000, 20000L, 80);
        CategoryBudgetStatus clientB = calculator.evaluateCategory(Category.FOOD, 17000, 20000L, 90);

        assertEquals(LimitStatus.WARNING, clientA.status());
        assertEquals(LimitStatus.WITHIN_LIMIT, clientB.status());
    }

    @Test
    void spentExactlyAtThreshold_warning() {
        CategoryBudgetStatus food = calculator.evaluateCategory(Category.FOOD, 16000, 20000L, 80);

        assertEquals(80.0, food.usedPercent());
        assertEquals(LimitStatus.WARNING, food.status());
    }
}
