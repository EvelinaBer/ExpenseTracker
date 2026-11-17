package com.expensetracker.service;

import com.expensetracker.model.Category;
import com.expensetracker.model.RecordType;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

public record RecordInput(
        RecordType type,
        String amount,
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
        Category category,
        String description) {
}
