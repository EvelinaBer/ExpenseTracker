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
class ReliabilityCriteriaTest {

    private static final YearMonth MONTH = YearMonth.of(2026, 11);
    private static final LocalDate DATE = MONTH.atDay(10);

    @Autowired
    private BudgetService budgetService;

    @Autowired
    private ClientRepository clientRepository;

    private Long clientId;

    @BeforeEach
    void setUp() {
        clientId = clientRepository.save(new Client("Patikimumo bandymas")).getId();
    }

    private FinancialRecord add(RecordType type, String amount, Category category) {
        return budgetService.addRecord(clientId, new RecordInput(type, amount, DATE, category, null));
    }

    private MonthReport report() {
        return budgetService.getMonthReport(clientId, MONTH);
    }

    private CategoryBudgetStatus food() {
        return report().categoryStatuses().stream()
                .filter(s -> s.category() == Category.FOOD)
                .findFirst()
                .orElseThrow();
    }

    @Test
    void criterion2_income1000_expenses350_balance650() {
        add(RecordType.INCOME, "1000", Category.SALARY);
        add(RecordType.EXPENSE, "200", Category.FOOD);
        add(RecordType.EXPENSE, "150", Category.TRANSPORT);

        assertEquals(65000, report().summary().balanceCents());
    }

    @Test
    void criterion3_limit200_expenses220_used110Percent_exceededBy20() {
        budgetService.setBudgetLimit(clientId, Category.FOOD, MONTH, "200");
        add(RecordType.EXPENSE, "220", Category.FOOD);

        assertEquals(110.0, food().usedPercent());
        assertEquals(2000, food().exceededByCents());
        assertEquals(LimitStatus.EXCEEDED, food().status());
    }

    @Test
    void criterion4_negativeZeroAndTextAmounts_areNotSaved() {
        assertThrows(InvalidDataException.class, () -> add(RecordType.EXPENSE, "-20", Category.FOOD));
        assertThrows(InvalidDataException.class, () -> add(RecordType.EXPENSE, "0", Category.FOOD));
        assertThrows(InvalidDataException.class, () -> add(RecordType.EXPENSE, "abc", Category.FOOD));

        assertEquals(0, report().records().size());
    }

    @Test
    void criterion5_editAndDelete_updateAllCalculations() {
        add(RecordType.INCOME, "1000", Category.SALARY);
        FinancialRecord expense = add(RecordType.EXPENSE, "350", Category.FOOD);

        budgetService.updateRecord(clientId, expense.getId(),
                new RecordInput(RecordType.EXPENSE, "400", DATE, Category.FOOD, null));
        assertEquals(60000, report().summary().balanceCents());

        budgetService.deleteRecord(clientId, expense.getId());
        assertEquals(100000, report().summary().balanceCents());
    }

    @Test
    void centsDecision_tenCentsPlusTwentyCents_isExactlyThirtyCents() {
        add(RecordType.EXPENSE, "0,10", Category.FOOD);
        add(RecordType.EXPENSE, "0,20", Category.FOOD);

        assertEquals(30, report().summary().totalExpenseCents());
    }

    @Test
    void centsDecision_hundredExpensesOfOneCent_isExactlyOneEuro() {
        for (int i = 0; i < 100; i++) {
            add(RecordType.EXPENSE, "0.01", Category.OTHER);
        }

        assertEquals(100, report().summary().totalExpenseCents());
    }
}
