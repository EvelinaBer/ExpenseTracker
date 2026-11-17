package com.expensetracker.service;

import com.expensetracker.budget.BudgetCalculator;
import com.expensetracker.budget.CategoryBudgetStatus;
import com.expensetracker.budget.MoneyConverter;
import com.expensetracker.budget.MonthlySummary;
import com.expensetracker.budget.RecordValidator;
import com.expensetracker.model.BudgetLimit;
import com.expensetracker.model.Category;
import com.expensetracker.model.Client;
import com.expensetracker.model.FinancialRecord;
import com.expensetracker.repository.BudgetLimitRepository;
import com.expensetracker.repository.ClientRepository;
import com.expensetracker.repository.FinancialRecordRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.YearMonth;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

@Service
@Transactional
public class BudgetService {

    private final ClientRepository clientRepository;
    private final FinancialRecordRepository recordRepository;
    private final BudgetLimitRepository limitRepository;

    private final RecordValidator validator = new RecordValidator();
    private final BudgetCalculator calculator = new BudgetCalculator();

    public BudgetService(ClientRepository clientRepository,
                         FinancialRecordRepository recordRepository,
                         BudgetLimitRepository limitRepository) {
        this.clientRepository = clientRepository;
        this.recordRepository = recordRepository;
        this.limitRepository = limitRepository;
    }


    @Transactional(readOnly = true)
    public List<Client> getAllClients() {
        return clientRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Client getClient(Long clientId) {
        return clientRepository.findById(clientId)
                .orElseThrow(() -> new RecordNotFoundException("Klientas nerastas."));
    }


    public FinancialRecord addRecord(Long clientId, RecordInput input) {
        Client client = getClient(clientId);
        FinancialRecord record = new FinancialRecord();
        record.setClient(client);
        applyInput(record, input);
        return recordRepository.save(record);
    }

    public FinancialRecord updateRecord(Long clientId, Long recordId, RecordInput input) {
        FinancialRecord record = getRecord(clientId, recordId);
        applyInput(record, input);
        return recordRepository.save(record);
    }

    public void deleteRecord(Long clientId, Long recordId) {
        FinancialRecord record = getRecord(clientId, recordId);
        recordRepository.delete(record);
    }


    @Transactional(readOnly = true)
    public FinancialRecord getRecord(Long clientId, Long recordId) {
        return recordRepository.findByIdAndClientId(recordId, clientId)
                .orElseThrow(() -> new RecordNotFoundException("Įrašas nerastas šio kliento duomenyse."));
    }


    private void applyInput(FinancialRecord record, RecordInput input) {
        long amountCents = MoneyConverter.eurosToCents(input.amount());
        validator.validateRecord(input.type(), amountCents, input.date(), input.category());

        record.setType(input.type());
        record.setAmountCents(amountCents);
        record.setRecordDate(input.date());
        record.setCategory(input.category());
        record.setDescription(input.description());
    }


    public BudgetLimit setBudgetLimit(Long clientId, Category category, YearMonth month, String limitText) {
        Client client = getClient(clientId);
        long limitCents = MoneyConverter.eurosToCents(limitText);
        validator.validateLimit(category, limitCents);

        BudgetLimit limit = limitRepository
                .findByClientIdAndCategoryAndBudgetYearAndBudgetMonth(
                        clientId, category, month.getYear(), month.getMonthValue())
                .orElseGet(() -> new BudgetLimit(client, category, month, limitCents));
        limit.setLimitCents(limitCents);
        return limitRepository.save(limit);
    }


    @Transactional(readOnly = true)
    public MonthReport getMonthReport(Long clientId, YearMonth month) {
        getClient(clientId);

        List<FinancialRecord> records = recordRepository.findByClientIdAndRecordDateBetweenOrderByRecordDateAscIdAsc(
                clientId, month.atDay(1), month.atEndOfMonth());

        Map<Category, Long> limits = new EnumMap<>(Category.class);
        for (BudgetLimit limit : limitRepository.findByClientIdAndBudgetYearAndBudgetMonth(
                clientId, month.getYear(), month.getMonthValue())) {
            limits.put(limit.getCategory(), limit.getLimitCents());
        }

        MonthlySummary summary = calculator.calculateMonthlySummary(records);
        List<CategoryBudgetStatus> statuses = calculator.evaluateCategories(records, limits);
        return new MonthReport(month, records, summary, statuses);
    }
}
