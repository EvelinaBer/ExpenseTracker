package com.expensetracker.service;

import com.expensetracker.budget.CategoryBudgetStatus;
import com.expensetracker.budget.InvalidDataException;
import com.expensetracker.budget.LimitStatus;
import com.expensetracker.model.Category;
import com.expensetracker.model.Client;
import com.expensetracker.model.FinancialRecord;
import com.expensetracker.model.RecordType;
import com.expensetracker.repository.ClientRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.YearMonth;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@WithMockUser(roles = "OWNER")
class BudgetScenarioTest {

    private static final YearMonth MONTH = YearMonth.of(2026, 11);
    private static final LocalDate DATE = MONTH.atDay(10);

    @Autowired
    private BudgetService budgetService;

    @Autowired
    private ClientRepository clientRepository;

    private Long clientId;

    @BeforeEach
    void setUp() {
        clientId = clientRepository.save(new Client("Testinis klientas")).getId();
        budgetService.addRecord(clientId, new RecordInput(RecordType.INCOME, "1000", DATE, Category.SALARY, null));
        budgetService.setBudgetLimit(clientId, Category.FOOD, MONTH, "200");
        budgetService.addRecord(clientId, new RecordInput(RecordType.EXPENSE, "50", DATE, Category.FOOD, null));
        budgetService.addRecord(clientId, new RecordInput(RecordType.EXPENSE, "120", DATE, Category.FOOD, null));
    }

    private CategoryBudgetStatus foodStatus(MonthReport report) {
        return report.categoryStatuses().stream()
                .filter(s -> s.category() == Category.FOOD)
                .findFirst()
                .orElseThrow();
    }

    @Test
    void fullScenario_balance830_food85Percent_thenExceededBy20() {
        MonthReport report = budgetService.getMonthReport(clientId, MONTH);
        assertEquals(83000, report.summary().balanceCents());
        assertEquals(85.0, foodStatus(report).usedPercent());
        assertEquals(3000, foodStatus(report).remainingCents());

        budgetService.addRecord(clientId, new RecordInput(RecordType.EXPENSE, "50", DATE, Category.FOOD, null));

        MonthReport updated = budgetService.getMonthReport(clientId, MONTH);
        assertEquals(LimitStatus.EXCEEDED, foodStatus(updated).status());
        assertEquals(2000, foodStatus(updated).exceededByCents());
        assertEquals(1, updated.exceededCategories().size());
    }

    @Test
    void invalidAmount_recordIsNotSaved() {
        int before = budgetService.getMonthReport(clientId, MONTH).records().size();

        InvalidDataException e = assertThrows(InvalidDataException.class, () ->
                budgetService.addRecord(clientId, new RecordInput(RecordType.EXPENSE, "-20", DATE, Category.FOOD, null)));

        assertEquals("Suma turi būti didesnė už 0.", e.getMessage());
        assertEquals(before, budgetService.getMonthReport(clientId, MONTH).records().size());
    }

    @Test
    void editingAndDeletingRecord_updatesCalculations() {
        FinancialRecord expense = budgetService.getMonthReport(clientId, MONTH).records().stream()
                .filter(r -> r.getAmountCents() == 12000)
                .findFirst()
                .orElseThrow();

        budgetService.updateRecord(clientId, expense.getId(),
                new RecordInput(RecordType.EXPENSE, "150", DATE, Category.FOOD, null));
        assertEquals(LimitStatus.REACHED, foodStatus(budgetService.getMonthReport(clientId, MONTH)).status());

        budgetService.deleteRecord(clientId, expense.getId());
        MonthReport report = budgetService.getMonthReport(clientId, MONTH);
        assertEquals(5000, foodStatus(report).spentCents());
        assertEquals(95000, report.summary().balanceCents());
    }

    @Test
    void settingLimitAgain_changesExistingLimit() {
        budgetService.setBudgetLimit(clientId, Category.FOOD, MONTH, "340");

        assertEquals(34000L, foodStatus(budgetService.getMonthReport(clientId, MONTH)).limitCents());
        assertEquals(50.0, foodStatus(budgetService.getMonthReport(clientId, MONTH)).usedPercent());
    }
}
