package com.nassir.expensetracker.tools;

import com.nassir.expensetracker.model.Expense;
import com.nassir.expensetracker.repository.ExpenseRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class ExpenseToolsTest {

    private ExpenseRepository repository;
    private ExpenseTools tools;

    @BeforeEach
    void setUp() {
        repository = mock(ExpenseRepository.class);
        tools = new ExpenseTools(repository);
    }

    @Test
    void addExpense_rejectsZeroAmount() {
        String result = tools.add_expense(BigDecimal.ZERO, "food", "lunch");

        assertThat(result).startsWith("Error");
        verify(repository, never()).save(any());
    }

    @Test
    void addExpense_normalizesCategory() {
        when(repository.save(any(Expense.class))).thenAnswer(inv -> inv.getArgument(0));

        tools.add_expense(new BigDecimal("250"), "  FOOD ", "lunch");

        ArgumentCaptor<Expense> captor = ArgumentCaptor.forClass(Expense.class);
        verify(repository).save(captor.capture());
        assertThat(captor.getValue().getCategory()).isEqualTo("food");
    }

    @Test
    void listExpenses_invalidMonth_returnsError() {
        assertThat(tools.list_expenses("nov")).startsWith("Error");
    }

    @Test
    void listExpenses_emptyMonth_saysNoExpenses() {
        when(repository.findByExpenseDateBetweenOrderByExpenseDateAscIdAsc(any(), any()))
                .thenReturn(List.of());

        assertThat(tools.list_expenses("2026-10")).isEqualTo("No expenses found for 2026-10.");
    }

    @Test
    void getSummary_normalizesCategory() {
        when(repository.sumByCategoryAndDateRange(eq("food"), any(), any()))
                .thenReturn(new BigDecimal("600"));

        assertThat(tools.get_summary("FOOD", "2026-11")).contains("food").contains("₹600");
    }

    @Test
    void deleteExpense_unknownId_returnsError() {
        when(repository.existsById(99L)).thenReturn(false);

        assertThat(tools.delete_expense(99L)).startsWith("Error");
        verify(repository, never()).deleteById(any());
    }

    @Test
    void updateExpense_unknownId_returnsError() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThat(tools.update_expense(99L, null, null, null)).startsWith("Error");
    }
}