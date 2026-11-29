package com.nassir.expensetracker.repository;

import com.nassir.expensetracker.model.Expense;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public interface ExpenseRepository extends JpaRepository<Expense, Long> {

    List<Expense> findByExpenseDateBetweenOrderByExpenseDateAscIdAsc(LocalDate from, LocalDate to);

    @Query("select coalesce(sum(e.amount), 0) from Expense e " +
            "where e.category = :category and e.expenseDate between :from and :to")
    BigDecimal sumByCategoryAndDateRange(@Param("category") String category,
                                         @Param("from") LocalDate from,
                                         @Param("to") LocalDate to);

    @Query("select distinct e.category from Expense e order by e.category")
    List<String> findDistinctCategories();
}