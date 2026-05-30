package fxa.projects.core;

import fxa.projects.models.Budget;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

public class BudgetManager {
    private final Map<String, Budget> budgets = new HashMap<>();

    public String buildBudgetKey(int budgetYear, int budgetMonth) {
        return String.format("%s%s", budgetYear, budgetMonth);
    }

    private long findBudgetId() {
        long id = 1;

        if (!budgets.isEmpty()) {
            for (Budget budget : budgets.values()) {
                if (budget.getId() > id) {
                    id = budget.getId();
                }
            }

            return id + 1;
        }

        return id;
    }

    public Budget createBudget(String description, String maxAmount, String year, String month) {
        String budgetKey = buildBudgetKey(Integer.parseInt(year), Integer.parseInt(month));
        Budget budget = Budget.builder()
                .id(findBudgetId())
                .description(description)
                .usedAmount(new BigDecimal(0))
                .maxAmount(new BigDecimal(maxAmount))
                .year(Integer.parseInt(year))
                .month(Integer.parseInt(month))
                .build();
        this.budgets.putIfAbsent(budgetKey, budget);
        return budget;
    }

    public Budget getBudget(int budgetYear, int budgetMonth) {
        String budgetKey = buildBudgetKey(budgetYear, budgetMonth);
        return budgets.getOrDefault(budgetKey, null);
    }

    public void setBudget(Budget budget) {
        String budgetKey = buildBudgetKey(budget.getYear(), budget.getMonth());
        this.budgets.put(budgetKey, budget);
    }

    public boolean isWithinBudget(BigDecimal expense, Budget budget) {
        return budget.getUsedAmount().add(expense).compareTo(budget.getMaxAmount()) <= 0;
    }
}
