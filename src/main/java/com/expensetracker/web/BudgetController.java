package com.expensetracker.web;

import com.expensetracker.budget.InvalidDataException;
import com.expensetracker.budget.LimitConflictException;
import com.expensetracker.model.Category;
import com.expensetracker.model.FinancialRecord;
import com.expensetracker.model.RecordType;
import com.expensetracker.security.TenantUser;
import com.expensetracker.service.BudgetService;
import com.expensetracker.service.MonthReport;
import com.expensetracker.service.RecordInput;
import com.expensetracker.service.RecordNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;

@Controller
public class BudgetController {

    private final BudgetService budgetService;

    public BudgetController(BudgetService budgetService) {
        this.budgetService = budgetService;
    }

    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    @GetMapping("/")
    public String home() {
        return "redirect:/dashboard";
    }

    @GetMapping("/dashboard")
    public String dashboard(@RequestParam(required = false) String month,
                            @AuthenticationPrincipal TenantUser user, Model model) {
        YearMonth selectedMonth = parseMonth(month);
        MonthReport report = budgetService.getMonthReport(user.getClientId(), selectedMonth);

        model.addAttribute("user", user);
        model.addAttribute("settings", budgetService.getSettings(user.getClientId()));
        model.addAttribute("month", selectedMonth);
        model.addAttribute("report", report);
        model.addAttribute("categories", Category.values());
        model.addAttribute("types", RecordType.values());
        model.addAttribute("today", LocalDate.now());
        return "dashboard";
    }

    @PostMapping("/records")
    public String addRecord(@ModelAttribute RecordInput input, @RequestParam String month,
                            @AuthenticationPrincipal TenantUser user, RedirectAttributes redirect) {
        try {
            FinancialRecord saved = budgetService.addRecord(user.getClientId(), input);
            redirect.addFlashAttribute("success", "Įrašas išsaugotas.");
            return "redirect:/dashboard?month=" + YearMonth.from(saved.getRecordDate());
        } catch (InvalidDataException | LimitConflictException e) {
            redirect.addFlashAttribute("error", "Įrašas neišsaugotas. " + e.getMessage());
            return "redirect:/dashboard?month=" + parseMonth(month);
        }
    }

    @GetMapping("/records/{id}/edit")
    public String editRecordPage(@PathVariable Long id, @AuthenticationPrincipal TenantUser user, Model model) {
        model.addAttribute("record", budgetService.getRecord(user.getClientId(), id));
        model.addAttribute("categories", Category.values());
        model.addAttribute("types", RecordType.values());
        return "edit-record";
    }

    @PostMapping("/records/{id}")
    public String updateRecord(@PathVariable Long id, @ModelAttribute RecordInput input,
                               @AuthenticationPrincipal TenantUser user, RedirectAttributes redirect) {
        try {
            FinancialRecord saved = budgetService.updateRecord(user.getClientId(), id, input);
            redirect.addFlashAttribute("success", "Įrašas atnaujintas.");
            return "redirect:/dashboard?month=" + YearMonth.from(saved.getRecordDate());
        } catch (InvalidDataException | LimitConflictException e) {
            redirect.addFlashAttribute("error", "Pakeitimai neišsaugoti. " + e.getMessage());
            return "redirect:/records/" + id + "/edit";
        }
    }

    @PostMapping("/records/{id}/delete")
    public String deleteRecord(@PathVariable Long id, @RequestParam String month,
                               @AuthenticationPrincipal TenantUser user, RedirectAttributes redirect) {
        budgetService.deleteRecord(user.getClientId(), id);
        redirect.addFlashAttribute("success", "Įrašas ištrintas.");
        return "redirect:/dashboard?month=" + parseMonth(month);
    }

    @PostMapping("/limits")
    public String setLimit(@RequestParam(required = false) Category category,
                           @RequestParam(required = false) String limit,
                           @RequestParam String month,
                           @AuthenticationPrincipal TenantUser user, RedirectAttributes redirect) {
        YearMonth selectedMonth = parseMonth(month);
        try {
            budgetService.setBudgetLimit(user.getClientId(), category, selectedMonth, limit);
            redirect.addFlashAttribute("success", "Limitas išsaugotas.");
        } catch (InvalidDataException e) {
            redirect.addFlashAttribute("error", "Limitas neišsaugotas. " + e.getMessage());
        }
        return "redirect:/dashboard?month=" + selectedMonth;
    }

    @PostMapping("/settings")
    public String updateSettings(@RequestParam int warningThresholdPercent,
                                 @RequestParam(defaultValue = "false") boolean strictMode,
                                 @RequestParam String month,
                                 @AuthenticationPrincipal TenantUser user, RedirectAttributes redirect) {
        try {
            budgetService.updateSettings(user.getClientId(), warningThresholdPercent, strictMode);
            redirect.addFlashAttribute("success", "Nustatymai išsaugoti.");
        } catch (InvalidDataException e) {
            redirect.addFlashAttribute("error", "Nustatymai neišsaugoti. " + e.getMessage());
        }
        return "redirect:/dashboard?month=" + parseMonth(month);
    }

    @ExceptionHandler(RecordNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String handleNotFound(RecordNotFoundException e, Model model) {
        model.addAttribute("message", e.getMessage());
        return "not-found";
    }

    @ExceptionHandler(AccessDeniedException.class)
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public String handleAccessDenied() {
        return "access-denied";
    }

    private YearMonth parseMonth(String month) {
        if (month == null || month.isBlank()) {
            return YearMonth.now();
        }
        try {
            return YearMonth.parse(month);
        } catch (DateTimeParseException e) {
            return YearMonth.now();
        }
    }
}
