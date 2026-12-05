package com.nassir.expensetracker.tools;

import com.nassir.expensetracker.model.Expense;
import com.nassir.expensetracker.repository.ExpenseRepository;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Optional;

@Service
public class ExpenseTools {

    private final ExpenseRepository repository;

    public ExpenseTools(ExpenseRepository repository) {
        this.repository = repository;
    }

    @Tool(description = "Adds a new expense dated today. Use when the user says they spent money. First call list_categories and reuse an existing category if one fits; create a new one only if none fits.")
    public String add_expense(
            @ToolParam(description = "Amount spent in rupees, e.g. 250") BigDecimal amount,
            @ToolParam(description = "Short category such as food, travel, rent, shopping") String category,
            @ToolParam(description = "Optional short note, e.g. 'lunch'", required = false) String note) {

        if (amount == null || amount.signum() <= 0) {
            return "Error: amount must be greater than 0.";
        }
        if (category == null || category.isBlank()) {
            return "Error: category is required.";
        }

        Expense saved = repository.save(new Expense(
                amount,
                category.trim().toLowerCase(),
                note,
                LocalDate.now()));

        return "Saved expense #" + saved.getId() + ": ₹" + saved.getAmount()
                + " on " + saved.getCategory() + " (" + saved.getExpenseDate() + ")";
    }

    @Tool(description = "Lists expenses for a month with a total. Use for questions like 'what did I spend this month?'. If month is omitted, the current month is used.")
    public String list_expenses(
            @ToolParam(description = "Month in yyyy-MM format, e.g. 2026-11", required = false) String month) {

        YearMonth ym;
        try {
            ym = parseMonth(month);
        } catch (IllegalArgumentException e) {
            return "Error: " + e.getMessage();
        }

        List<Expense> expenses = repository
                .findByExpenseDateBetweenOrderByExpenseDateAscIdAsc(ym.atDay(1), ym.atEndOfMonth());

        if (expenses.isEmpty()) {
            return "No expenses found for " + ym + ".";
        }

        StringBuilder sb = new StringBuilder("Expenses for " + ym + ":\n");
        BigDecimal total = BigDecimal.ZERO;
        for (Expense e : expenses) {
            sb.append("#").append(e.getId()).append(" ")
                    .append(e.getExpenseDate()).append(" | ")
                    .append(e.getCategory()).append(" | ₹")
                    .append(e.getAmount()).append(" | ")
                    .append(e.getNote() == null ? "" : e.getNote()).append("\n");
            total = total.add(e.getAmount());
        }
        sb.append("Total: ₹").append(total);
        return sb.toString();
    }

    @Tool(description = "Returns the total spent on one category in a month. Use for questions like 'how much did I spend on food this month?'. If month is omitted, the current month is used.")
    public String get_summary(
            @ToolParam(description = "Category such as food, travel, rent") String category,
            @ToolParam(description = "Month in yyyy-MM format, e.g. 2026-11", required = false) String month) {

        if (category == null || category.isBlank()) {
            return "Error: category is required.";
        }

        YearMonth ym;
        try {
            ym = parseMonth(month);
        } catch (IllegalArgumentException e) {
            return "Error: " + e.getMessage();
        }

        String normalized = category.trim().toLowerCase();
        BigDecimal total = repository.sumByCategoryAndDateRange(normalized, ym.atDay(1), ym.atEndOfMonth());

        return "Total spent on " + normalized + " in " + ym + ": ₹" + total;
    }

    @Tool(description = "Lists the categories already used in recorded expenses. Call this before add_expense so an existing category can be reused.")
    public String list_categories() {
        List<String> categories = repository.findDistinctCategories();
        if (categories.isEmpty()) {
            return "No categories yet.";
        }
        return String.join(", ", categories);
    }

    @Tool(description = "Deletes an expense by id. Call list_expenses first to find the id, and confirm with the user before deleting.")
    public String delete_expense(
            @ToolParam(description = "Id of the expense, as shown by list_expenses") Long id) {
        if (id == null || !repository.existsById(id)) {
            return "Error: no expense with id " + id + ".";
        }
        repository.deleteById(id);
        return "Deleted expense #" + id + ".";
    }

    @Tool(description = "Updates an existing expense by id. Only the fields provided are changed. Call list_expenses first to find the id.")
    public String update_expense(
            @ToolParam(description = "Id of the expense, as shown by list_expenses") Long id,
            @ToolParam(description = "New amount in rupees", required = false) BigDecimal amount,
            @ToolParam(description = "New category", required = false) String category,
            @ToolParam(description = "New note", required = false) String note) {

        Optional<Expense> found = (id == null) ? Optional.empty() : repository.findById(id);
        if (found.isEmpty()) {
            return "Error: no expense with id " + id + ".";
        }
        Expense e = found.get();
        if (amount != null) {
            if (amount.signum() <= 0) {
                return "Error: amount must be greater than 0.";
            }
            e.setAmount(amount);
        }
        if (category != null && !category.isBlank()) {
            e.setCategory(category.trim().toLowerCase());
        }
        if (note != null) {
            e.setNote(note);
        }
        repository.save(e);
        return "Updated expense #" + id + ": ₹" + e.getAmount() + " on " + e.getCategory()
                + " (" + e.getExpenseDate() + ")";
    }


    private YearMonth parseMonth(String month) {
        if (month == null || month.isBlank()) {
            return YearMonth.now();
        }
        try {
            return YearMonth.parse(month.trim());
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("month must be in yyyy-MM format, e.g. 2026-11.");
        }
    }
}