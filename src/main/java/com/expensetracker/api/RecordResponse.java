package com.expensetracker.api;

import com.expensetracker.model.Category;
import com.expensetracker.model.FinancialRecord;
import com.expensetracker.model.RecordType;

import java.time.LocalDate;

public record RecordResponse(
        Long id,
        RecordType type,
        long amountCents,
        LocalDate date,
        Category category,
        String description) {

    public static RecordResponse from(FinancialRecord record) {
        return new RecordResponse(record.getId(), record.getType(), record.getAmountCents(),
                record.getRecordDate(), record.getCategory(), record.getDescription());
    }
}
