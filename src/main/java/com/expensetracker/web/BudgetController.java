package com.expensetracker.web;

import com.expensetracker.budget.InvalidDataException;
import com.expensetracker.model.Category;
import com.expensetracker.model.FinancialRecord;
import com.expensetracker.model.RecordType;
import com.expensetracker.service.BudgetService;
import com.expensetracker.service.MonthReport;
import com.expensetracker.service.RecordInput;
import com.expensetracker.service.RecordNotFoundException;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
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

    private static final String CLIENT_ID = "clientId";

    private final BudgetService budgetService;

    public BudgetController(BudgetService budgetService) {
        this.budgetService = budgetService;
    }


    @GetMapping("/")
    public String selectClientPage(Model model) {
        model.addAttribute("clients", budgetService.getAllClients());
        return "select-client";
    }

    @PostMapping("/select-client")
    public String selectClient(@RequestParam Long clientId, HttpSession session) {
        budgetService.getClient(clientId);
        session.setAttribute(CLIENT_ID, clientId);
        return "redirect:/dashboard";
    }


    @GetMapping("/dashboard")
    public String dashboard(@RequestParam(required = false) String month, HttpSession session, Model model) {
        Long clientId = currentClientId(session);
        YearMonth selectedMonth = parseMonth(month);
        MonthReport report = budgetService.getMonthReport(clientId, selectedMonth);

        model.addAttribute("client", budgetService.getClient(clientId));
        model.addAttribute("month", selectedMonth);
        model.addAttribute("report", report);
        model.addAttribute("categories", Category.values());
        model.addAttribute("types", RecordType.values());
        model.addAttribute("today", LocalDate.now());
        return "dashboard";
    }

    @PostMapping("/records")
    public String addRecord(@ModelAttribute RecordInput input, @RequestParam String month,
                            HttpSession session, RedirectAttributes redirect) {
        Long clientId = currentClientId(session);
        try {
            FinancialRecord saved = budgetService.addRecord(clientId, input);
            redirect.addFlashAttribute("success", "Įrašas išsaugotas.");
            return "redirect:/dashboard?month=" + YearMonth.from(saved.getRecordDate());
        } catch (InvalidDataException e) {
            redirect.addFlashAttribute("error", "Įrašas neišsaugotas. " + e.getMessage());
            return "redirect:/dashboard?month=" + parseMonth(month);
        }
    }

    @GetMapping("/records/{id}/edit")
    public String editRecordPage(@PathVariable Long id, HttpSession session, Model model) {
        Long clientId = currentClientId(session);
        model.addAttribute("record", budgetService.getRecord(clientId, id));
        model.addAttribute("categories", Category.values());
        model.addAttribute("types", RecordType.values());
        return "edit-record";
    }

    @PostMapping("/records/{id}")
    public String updateRecord(@PathVariable Long id, @ModelAttribute RecordInput input,
                               HttpSession session, RedirectAttributes redirect) {
        Long clientId = currentClientId(session);
        try {
            FinancialRecord saved = budgetService.updateRecord(clientId, id, input);
            redirect.addFlashAttribute("success", "Įrašas atnaujintas.");
            return "redirect:/dashboard?month=" + YearMonth.from(saved.getRecordDate());
        } catch (InvalidDataException e) {
            redirect.addFlashAttribute("error", "Pakeitimai neišsaugoti. " + e.getMessage());
            return "redirect:/records/" + id + "/edit";
        }
    }

    @PostMapping("/records/{id}/delete")
    public String deleteRecord(@PathVariable Long id, @RequestParam String month,
                               HttpSession session, RedirectAttributes redirect) {
        Long clientId = currentClientId(session);
        budgetService.deleteRecord(clientId, id);
        redirect.addFlashAttribute("success", "Įrašas ištrintas.");
        return "redirect:/dashboard?month=" + parseMonth(month);
    }


    @PostMapping("/limits")
    public String setLimit(@RequestParam(required = false) Category category,
                           @RequestParam(required = false) String limit,
                           @RequestParam String month,
                           HttpSession session, RedirectAttributes redirect) {
        Long clientId = currentClientId(session);
        YearMonth selectedMonth = parseMonth(month);
        try {
            budgetService.setBudgetLimit(clientId, category, selectedMonth, limit);
            redirect.addFlashAttribute("success", "Limitas išsaugotas.");
        } catch (InvalidDataException e) {
            redirect.addFlashAttribute("error", "Limitas neišsaugotas. " + e.getMessage());
        }
        return "redirect:/dashboard?month=" + selectedMonth;
    }

    @ExceptionHandler(RecordNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String handleNotFound(RecordNotFoundException e, Model model) {
        model.addAttribute("message", e.getMessage());
        return "not-found";
    }

    @ExceptionHandler(NoClientSelectedException.class)
    public String handleNoClient() {
        return "redirect:/";
    }


    private Long currentClientId(HttpSession session) {
        Long clientId = (Long) session.getAttribute(CLIENT_ID);
        if (clientId == null) {
            throw new NoClientSelectedException();
        }
        return clientId;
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
