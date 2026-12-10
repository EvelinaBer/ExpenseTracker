package com.expensetracker.config;

import com.expensetracker.model.AppUser;
import com.expensetracker.model.BudgetLimit;
import com.expensetracker.model.Category;
import com.expensetracker.model.Client;
import com.expensetracker.model.FinancialRecord;
import com.expensetracker.model.RecordType;
import com.expensetracker.model.Role;
import com.expensetracker.repository.AppUserRepository;
import com.expensetracker.repository.BudgetLimitRepository;
import com.expensetracker.repository.ClientRepository;
import com.expensetracker.repository.FinancialRecordRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.YearMonth;

@Component
public class SampleDataLoader implements CommandLineRunner {

    private final ClientRepository clientRepository;
    private final FinancialRecordRepository recordRepository;
    private final BudgetLimitRepository limitRepository;
    private final AppUserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final int defaultWarningThreshold;

    public SampleDataLoader(ClientRepository clientRepository,
                            FinancialRecordRepository recordRepository,
                            BudgetLimitRepository limitRepository,
                            AppUserRepository userRepository,
                            PasswordEncoder passwordEncoder,
                            @Value("${app.default-warning-threshold}") int defaultWarningThreshold) {
        this.clientRepository = clientRepository;
        this.recordRepository = recordRepository;
        this.limitRepository = limitRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.defaultWarningThreshold = defaultWarningThreshold;
    }

    @Override
    public void run(String... args) {
        if (clientRepository.count() > 0) {
            return;
        }
        YearMonth month = YearMonth.now();

        Client onaFamily = clientRepository.save(new Client("Onaičių šeima", defaultWarningThreshold, false));
        addUser("ona", "ona123", Role.OWNER, onaFamily);
        addUser("jonas", "jonas123", Role.MEMBER, onaFamily);
        addRecord(onaFamily, RecordType.INCOME, 100000, month.atDay(1), Category.SALARY, "Atlyginimas");
        addRecord(onaFamily, RecordType.EXPENSE, 5000, month.atDay(3), Category.FOOD, "Maxima");
        addRecord(onaFamily, RecordType.EXPENSE, 12000, month.atDay(5), Category.FOOD, "Turgus");
        limitRepository.save(new BudgetLimit(onaFamily, Category.FOOD, month, 20000));

        Client petrasFamily = clientRepository.save(new Client("Petraičių šeima", defaultWarningThreshold, false));
        addUser("petras", "petras123", Role.OWNER, petrasFamily);
        addUser("ieva", "ieva123", Role.MEMBER, petrasFamily);
        addRecord(petrasFamily, RecordType.INCOME, 150000, month.atDay(1), Category.SALARY, "Atlyginimas");
        addRecord(petrasFamily, RecordType.EXPENSE, 8000, month.atDay(2), Category.FOOD, "Lidl");
        addRecord(petrasFamily, RecordType.EXPENSE, 6500, month.atDay(4), Category.TRANSPORT, "Degalai");
        limitRepository.save(new BudgetLimit(petrasFamily, Category.FOOD, month, 30000));
        limitRepository.save(new BudgetLimit(petrasFamily, Category.TRANSPORT, month, 5000));
    }

    private void addUser(String username, String password, Role role, Client client) {
        userRepository.save(new AppUser(username, passwordEncoder.encode(password), role, client));
    }

    private void addRecord(Client client, RecordType type, long amountCents, LocalDate date,
                           Category category, String description) {
        FinancialRecord record = new FinancialRecord(type, amountCents, date, category);
        record.setClient(client);
        record.setDescription(description);
        recordRepository.save(record);
    }
}
