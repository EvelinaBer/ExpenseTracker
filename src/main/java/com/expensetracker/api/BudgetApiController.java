package com.expensetracker.api;

import com.expensetracker.budget.BudgetSettings;
import com.expensetracker.model.BudgetLimit;
import com.expensetracker.security.TenantUser;
import com.expensetracker.service.BudgetService;
import com.expensetracker.service.RecordInput;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.time.YearMonth;

@RestController
@RequestMapping("/api")
public class BudgetApiController {

    private final BudgetService budgetService;

    public BudgetApiController(BudgetService budgetService) {
        this.budgetService = budgetService;
    }

    @GetMapping("/report")
    public MonthReportResponse report(@RequestParam(required = false) String month,
                                      @AuthenticationPrincipal TenantUser user) {
        return MonthReportResponse.from(budgetService.getMonthReport(user.getClientId(), parseMonth(month)));
    }

    @GetMapping("/records/{id}")
    public RecordResponse getRecord(@PathVariable Long id, @AuthenticationPrincipal TenantUser user) {
        return RecordResponse.from(budgetService.getRecord(user.getClientId(), id));
    }

    @PostMapping("/records")
    @ResponseStatus(HttpStatus.CREATED)
    public RecordResponse addRecord(@RequestBody RecordInput input, @AuthenticationPrincipal TenantUser user) {
        return RecordResponse.from(budgetService.addRecord(user.getClientId(), input));
    }

    @PutMapping("/records/{id}")
    public RecordResponse updateRecord(@PathVariable Long id, @RequestBody RecordInput input,
                                       @AuthenticationPrincipal TenantUser user) {
        return RecordResponse.from(budgetService.updateRecord(user.getClientId(), id, input));
    }

    @DeleteMapping("/records/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteRecord(@PathVariable Long id, @AuthenticationPrincipal TenantUser user) {
        budgetService.deleteRecord(user.getClientId(), id);
    }

    @PutMapping("/limits")
    public LimitResponse setLimit(@RequestBody LimitRequest request, @AuthenticationPrincipal TenantUser user) {
        BudgetLimit limit = budgetService.setBudgetLimit(
                user.getClientId(), request.category(), parseMonth(request.month()), request.limit());
        return LimitResponse.from(limit);
    }

    @GetMapping("/settings")
    public BudgetSettings getSettings(@AuthenticationPrincipal TenantUser user) {
        return budgetService.getSettings(user.getClientId());
    }

    @PutMapping("/settings")
    public BudgetSettings updateSettings(@RequestBody BudgetSettings settings, @AuthenticationPrincipal TenantUser user) {
        return budgetService.updateSettings(
                user.getClientId(), settings.warningThresholdPercent(), settings.strictMode());
    }

    private YearMonth parseMonth(String month) {
        if (month == null || month.isBlank()) {
            return YearMonth.now();
        }
        return YearMonth.parse(month);
    }
}
