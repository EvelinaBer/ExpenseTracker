package com.expensetracker.service;

import com.expensetracker.model.Category;
import com.expensetracker.model.Client;
import com.expensetracker.model.FinancialRecord;
import com.expensetracker.model.RecordType;
import com.expensetracker.repository.ClientRepository;
import com.expensetracker.repository.FinancialRecordRepository;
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
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@WithMockUser(roles = "OWNER")
class ClientIsolationTest {

    private static final YearMonth MONTH = YearMonth.of(2026, 11);
    private static final LocalDate DATE = MONTH.atDay(10);

    @Autowired
    private BudgetService budgetService;

    @Autowired
    private ClientRepository clientRepository;

    @Autowired
    private FinancialRecordRepository recordRepository;

    private Long clientA;
    private Long clientB;
    private Long recordOfA;

    @BeforeEach
    void setUp() {
        clientA = clientRepository.save(new Client("Klientas A")).getId();
        clientB = clientRepository.save(new Client("Klientas B")).getId();
        recordOfA = budgetService.addRecord(clientA,
                new RecordInput(RecordType.EXPENSE, "50", DATE, Category.FOOD, "A išlaida")).getId();
    }

    @Test
    void clientB_cannotReadRecordOfClientA() {
        assertThrows(RecordNotFoundException.class, () -> budgetService.getRecord(clientB, recordOfA));
    }

    @Test
    void clientB_cannotChangeRecordOfClientA() {
        RecordInput change = new RecordInput(RecordType.EXPENSE, "999", DATE, Category.FOOD, "pakeista");

        assertThrows(RecordNotFoundException.class, () -> budgetService.updateRecord(clientB, recordOfA, change));

        FinancialRecord unchanged = recordRepository.findById(recordOfA).orElseThrow();
        assertEquals(5000, unchanged.getAmountCents());
    }

    @Test
    void clientB_cannotDeleteRecordOfClientA() {
        assertThrows(RecordNotFoundException.class, () -> budgetService.deleteRecord(clientB, recordOfA));

        assertTrue(recordRepository.findById(recordOfA).isPresent());
    }

    @Test
    void monthReportOfClientB_doesNotContainDataOfClientA() {
        MonthReport reportB = budgetService.getMonthReport(clientB, MONTH);

        assertTrue(reportB.records().isEmpty());
        assertEquals(0, reportB.summary().totalExpenseCents());
        assertEquals(1, budgetService.getMonthReport(clientA, MONTH).records().size());
    }
}
