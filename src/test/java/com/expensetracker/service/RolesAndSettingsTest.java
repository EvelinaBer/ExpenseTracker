package com.expensetracker.service;

import com.expensetracker.budget.CategoryBudgetStatus;
import com.expensetracker.budget.LimitConflictException;
import com.expensetracker.budget.LimitStatus;
import com.expensetracker.model.BudgetLimit;
import com.expensetracker.model.Category;
import com.expensetracker.model.Client;
import com.expensetracker.model.FinancialRecord;
import com.expensetracker.model.RecordType;
import com.expensetracker.repository.BudgetLimitRepository;
import com.expensetracker.repository.ClientRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.YearMonth;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@WithMockUser(roles = "OWNER")
class RolesAndSettingsTest {

    private static final YearMonth MONTH = YearMonth.of(2026, 11);
    private static final LocalDate DATE = MONTH.atDay(10);

    @Autowired
    private BudgetService budgetService;

    @Autowired
    private ClientRepository clientRepository;

    @Autowired
    private BudgetLimitRepository limitRepository;

    private Long clientA;
    private Long clientB;

    @BeforeEach
    void setUp() {
        clientA = createClientWithFood170OfLimit200("Organizacija A");
        clientB = createClientWithFood170OfLimit200("Organizacija B");
    }

    private Long createClientWithFood170OfLimit200(String name) {
        Client client = clientRepository.save(new Client(name));
        limitRepository.save(new BudgetLimit(client, Category.FOOD, MONTH, 20000));
        Long id = client.getId();
        budgetService.addRecord(id, expense("50"));
        budgetService.addRecord(id, expense("120"));
        return id;
    }

    private RecordInput expense(String amount) {
        return new RecordInput(RecordType.EXPENSE, amount, DATE, Category.FOOD, null);
    }

    private CategoryBudgetStatus food(Long clientId) {
        return budgetService.getMonthReport(clientId, MONTH).categoryStatuses().stream()
                .filter(s -> s.category() == Category.FOOD)
                .findFirst()
                .orElseThrow();
    }

    @Test
    @WithMockUser(roles = "MEMBER")
    void member_cannotSetLimit() {
        assertThrows(AccessDeniedException.class,
                () -> budgetService.setBudgetLimit(clientA, Category.FOOD, MONTH, "500"));
    }

    @Test
    @WithMockUser(roles = "MEMBER")
    void member_cannotChangeSettings() {
        assertThrows(AccessDeniedException.class, () -> budgetService.updateSettings(clientA, 50, true));
    }

    @Test
    @WithMockUser(roles = "MEMBER")
    void member_canAddRecord() {
        assertDoesNotThrow(() -> budgetService.addRecord(clientA, expense("10")));
    }

    @Test
    void strictModeInA_rejectsOverLimitExpense_whileBStillAcceptsIt() {
        budgetService.updateSettings(clientA, 80, true);

        assertThrows(LimitConflictException.class, () -> budgetService.addRecord(clientA, expense("50")));
        budgetService.addRecord(clientB, expense("50"));

        assertEquals(17000, food(clientA).spentCents());
        assertEquals(LimitStatus.WARNING, food(clientA).status());
        assertEquals(22000, food(clientB).spentCents());
        assertEquals(LimitStatus.EXCEEDED, food(clientB).status());
    }

    @Test
    void strictMode_allowsExpenseThatExactlyReachesLimit() {
        budgetService.updateSettings(clientA, 80, true);

        budgetService.addRecord(clientA, expense("30"));

        assertEquals(LimitStatus.REACHED, food(clientA).status());
    }

    @Test
    void strictMode_rejectsEditThatWouldExceedLimit_andKeepsOldAmount() {
        budgetService.updateSettings(clientA, 80, true);
        FinancialRecord record = budgetService.addRecord(clientA, expense("10"));

        assertThrows(LimitConflictException.class, () -> budgetService.updateRecord(clientA, record.getId(), expense("40")));

        assertEquals(1000, budgetService.getRecord(clientA, record.getId()).getAmountCents());
    }

    @Test
    void changingThresholdOfA_changesOnlyResultOfA() {
        budgetService.updateSettings(clientA, 90, false);

        assertEquals(LimitStatus.WITHIN_LIMIT, food(clientA).status());
        assertEquals(LimitStatus.WARNING, food(clientB).status());
    }
}
