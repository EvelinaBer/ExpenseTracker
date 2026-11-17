package com.expensetracker.config;

import com.expensetracker.model.BudgetLimit;
import com.expensetracker.model.Category;
import com.expensetracker.model.Client;
import com.expensetracker.model.FinancialRecord;
import com.expensetracker.model.RecordType;
import com.expensetracker.repository.BudgetLimitRepository;
import com.expensetracker.repository.ClientRepository;
import com.expensetracker.repository.FinancialRecordRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.YearMonth;

@Component
public class SampleDataLoader implements CommandLineRunner {

    private final ClientRepository clientRepository;
    private final FinancialRecordRepository recordRepository;
    private final BudgetLimitRepository limitRepository;

    public SampleDataLoader(ClientRepository clientRepository,
                            FinancialRecordRepository recordRepository,
                            BudgetLimitRepository limitRepository) {
        this.clientRepository = clientRepository;
        this.recordRepository = recordRepository;
        this.limitRepository = limitRepository;
    }

    @Override
    public void run(String... args) {
        if (clientRepository.count() > 0) {
            return;
        }
        YearMonth month = YearMonth.now();

        Client ona = clientRepository.save(new Client("Ona Onaitė"));
        addRecord(ona, RecordType.INCOME, 100000, month.atDay(1), Category.SALARY, "Atlyginimas");
        addRecord(ona, RecordType.EXPENSE, 5000, month.atDay(3), Category.FOOD, "Maxima");
        addRecord(ona, RecordType.EXPENSE, 12000, month.atDay(5), Category.FOOD, "Turgus");
        limitRepository.save(new BudgetLimit(ona, Category.FOOD, month, 20000));

        Client petras = clientRepository.save(new Client("Petras Petraitis"));
        addRecord(petras, RecordType.INCOME, 150000, month.atDay(1), Category.SALARY, "Atlyginimas");
        addRecord(petras, RecordType.EXPENSE, 8000, month.atDay(2), Category.FOOD, "Lidl");
        addRecord(petras, RecordType.EXPENSE, 6500, month.atDay(4), Category.TRANSPORT, "Degalai");
        limitRepository.save(new BudgetLimit(petras, Category.FOOD, month, 30000));
        limitRepository.save(new BudgetLimit(petras, Category.TRANSPORT, month, 5000));
    }

    private void addRecord(Client client, RecordType type, long amountCents, LocalDate date,
                           Category category, String description) {
        FinancialRecord record = new FinancialRecord(type, amountCents, date, category);
        record.setClient(client);
        record.setDescription(description);
        recordRepository.save(record);
    }
}
