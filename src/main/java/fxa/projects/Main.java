package fxa.projects;

import fxa.projects.core.BudgetManager;
import fxa.projects.core.ExpenseTracker;
import fxa.projects.ui.ConsoleUI;

public class Main {
    static void main(String[] args) {
        BudgetManager budgetManager = new BudgetManager();
        ExpenseTracker expenseTracker = new ExpenseTracker(budgetManager);
        ConsoleUI consoleUI = new ConsoleUI(expenseTracker, budgetManager);

        consoleUI.start();
    }
}
