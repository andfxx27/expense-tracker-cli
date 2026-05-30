package fxa.projects.core;

import fxa.projects.models.Budget;
import fxa.projects.models.Expense;
import fxa.projects.models.ExpenseCategory;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class ExpenseTracker {
    private final BudgetManager budgetManager;
    private final List<Expense> expenses = new ArrayList<>();

    public ExpenseTracker(BudgetManager budgetManager) {
        this.budgetManager = budgetManager;
    }

    private long findExpenseId() {
        long id = 1;

        if (!this.expenses.isEmpty()) {
            for (Expense expense : this.expenses) {
                if (expense.getId() > id) {
                    id = expense.getId();
                }
            }

            return id + 1;
        }

        return id;
    }

    public Expense createExpense(String description, String amount, String expenseCategory) {
        Expense expense = Expense.builder()
                .id(findExpenseId())
                .description(description)
                .amount(new BigDecimal(amount))
                .category(ExpenseCategory.valueOf(expenseCategory))
                .createdDate(Instant.now())
                .build();

        ZonedDateTime expenseCreationDate = expense.getCreatedDate().atZone(ZoneId.systemDefault());
        Budget budget =
                this.budgetManager.getBudget(expenseCreationDate.getYear(), expenseCreationDate.getMonthValue());

        if (budget != null) {
            IO.println("Budget exists for year " + expenseCreationDate.getYear() + " and month "
                    + expenseCreationDate.getMonth().name());

            if (budgetManager.isWithinBudget(expense.getAmount(), budget)) {
                budget.setUsedAmount(budget.getUsedAmount().add(expense.getAmount()));
                this.budgetManager.setBudget(budget);
                this.expenses.add(expense);
                IO.println("Expense created & budget updated! Budget used amount: " + budget.getUsedAmount()
                        + ", max amount: " + budget.getMaxAmount());

                return expense;
            } else {
                IO.println("Expense exceeds maximum amount of " + budget.getMaxAmount());

                return null;
            }
        }

        return expense;
    }

    public void listExpenses() {
        String formattedHeader =
                String.format("%-10s\t%-10s\t%-50s\t%-20s\t%-10s", "ID", "Date", "Description", "Category", "Amount");

        IO.println(formattedHeader);

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd").withZone(ZoneId.systemDefault());

        for (Expense expense : this.expenses) {
            String formattedLine = String.format(
                    "%-10s\t%-10s\t%-50s\t%-20s\t%-10s",
                    expense.getId(),
                    formatter.format(expense.getCreatedDate()),
                    expense.getDescription(),
                    expense.getCategory().name(),
                    "$" + expense.getAmount());
            IO.println(formattedLine);
        }
    }

    public BigDecimal summaryTotalExpenses() {
        BigDecimal totalExpenses = new BigDecimal("0");
        for (Expense expense : this.expenses) {
            totalExpenses = totalExpenses.add(expense.getAmount());
        }
        return totalExpenses;
    }

    public Expense deleteExpense(long id) {
        Expense expense =
                this.expenses.stream().filter(e -> e.getId() == id).findFirst().orElse(null);
        if (expense == null) {
            return null;
        }

        this.expenses.removeIf(e -> e.getId() == id);

        ZonedDateTime expenseCreationDate = expense.getCreatedDate().atZone(ZoneId.systemDefault());
        Budget budget = this.budgetManager.getBudget(expenseCreationDate.getYear(), expenseCreationDate.getMonthValue());
        if (budget != null) {
            budget.setUsedAmount(budget.getUsedAmount().subtract(expense.getAmount()));
            this.budgetManager.setBudget(budget);
            IO.println("Budget updated after expense deletion!");
        } else {
            IO.println("Expense with id " + id + " is deleted and budget exists, but budget is not found");
        }

        return expense;
    }
}
