package com.expensetracker.repository;

import com.expensetracker.model.BudgetLimit;
import com.expensetracker.model.Category;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface BudgetLimitRepository extends JpaRepository<BudgetLimit, Long> {

    List<BudgetLimit> findByClientIdAndBudgetYearAndBudgetMonth(Long clientId, int budgetYear, int budgetMonth);

    Optional<BudgetLimit> findByClientIdAndCategoryAndBudgetYearAndBudgetMonth(
            Long clientId, Category category, int budgetYear, int budgetMonth);
}
