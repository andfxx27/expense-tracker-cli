package fxa.projects.ui;

import fxa.projects.core.BudgetManager;
import fxa.projects.core.ExpenseTracker;
import fxa.projects.helper.InputParser;
import fxa.projects.models.Budget;
import fxa.projects.models.Expense;

import java.util.Map;
import java.util.Scanner;

public class ConsoleUI {
    private final ExpenseTracker expenseTracker;
    private final BudgetManager budgetManager;

    public ConsoleUI(ExpenseTracker expenseTracker, BudgetManager budgetManager) {
        this.expenseTracker = expenseTracker;
        this.budgetManager = budgetManager;
    }

    public void start() {
        while (true) {
            Scanner in = new Scanner(System.in);

            String input = in.nextLine();
            String[] inputTokens = input.split(" ");
            String command = inputTokens[0];

            switch (command) {
                case "exit":
                    System.exit(0);
                    break;
                case "set-budget":
                    // set-budget --description "May 2026 Budget" --max-amount 100 --year 2026 --month 5
                    {
                        Map<String, String> parsedInputTokens = InputParser.parseInputTokens(inputTokens);

                        String description = parsedInputTokens.getOrDefault("description", null);
                        String maxAmount = parsedInputTokens.getOrDefault("max-amount", null);
                        String year = parsedInputTokens.getOrDefault("year", null);
                        String month = parsedInputTokens.getOrDefault("month", null);
                        boolean validInput = description != null && maxAmount != null && year != null && month != null;

                        if (validInput) {
                            Budget budget = this.budgetManager.createBudget(description, maxAmount, year, month);
                            IO.println("Budget created: " + budget);
                        } else {
                            IO.println("Invalid input, field \"description\" or field \"max-amount\" or \"year\" or"
                                    + " \"month\" might be uninitialized");
                        }
                    }
                    break;
                case "add":
                    {
                        // add --description "Lunch" --amount 20 --expense-category UTILITIES

                        Map<String, String> parsedInputTokens = InputParser.parseInputTokens(inputTokens);

                        String description = parsedInputTokens.getOrDefault("description", null);
                        String amount = parsedInputTokens.getOrDefault("amount", null);
                        String expenseCategory = parsedInputTokens.getOrDefault("expense-category", null);
                        boolean validInput = description != null && amount != null && expenseCategory != null;

                        if (validInput) {
                            Expense expense = this.expenseTracker.createExpense(description, amount, expenseCategory);
                            if (expense != null) {
                                IO.println("Expense created: " + expense);
                            } else {
                                IO.println("Failed to create expense: " + expense);
                            }
                        } else {
                            IO.println(
                                    "Invalid input, field \"description\" or \"amount\" or \"expense-category\" might"
                                            + " be uninitialized");
                        }
                    }
                    break;
                case "list":
                    this.expenseTracker.listExpenses();
                    break;
                case "summary":
                    IO.print("Expense summary: $" + this.expenseTracker.summaryTotalExpenses() + "\n");
                    break;
                case "delete":
                    String expenseId = inputTokens[1];
                    Expense expense = this.expenseTracker.deleteExpense(Long.parseLong(expenseId));
                    if (expense != null) {
                        IO.println("Expense deleted: " + expense);
                    } else {
                        IO.println("Failed to delete expense, expense id \"" + expenseId + "\" not found");
                    }
                    break;
            }
        }
    }
}
