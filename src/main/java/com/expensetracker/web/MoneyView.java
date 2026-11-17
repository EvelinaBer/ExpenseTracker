package com.expensetracker.web;

import com.expensetracker.budget.MoneyConverter;
import org.springframework.stereotype.Component;

@Component("money")
public class MoneyView {

    public String format(long cents) {
        return MoneyConverter.format(cents);
    }

    public String plain(long cents) {
        return MoneyConverter.toPlainText(cents);
    }
}
