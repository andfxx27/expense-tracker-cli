# expense-tracker-cli

Simple CLI based expense tracker app

## How to use

1. Clone the repo to your local machine
2. Run using an IDE (e.g. IntelliJ IDEA), or build into an executable .jar using tools such as Maven -
   `mvn clean install`
3. List of commands:
    1. `set-budget --description "<budgetDescription>" --max-amount <maxAmount> --year <year> --month <month>` - Set a
       budget at specified year and month
    2. `add --description "<expenseDescription>" --amount <amount> --expense-category <expenseCategory>` - Create a new
       expense, the category can be viewed at ExpenseCategory enum
    3. `list` - View all expenses
    4. `summary` - View total expenses amount
    5. `delete <expenseId>` - Delete expense by id

## Tech Stacks

- Standard Java Library (JDK 25)

## Project Idea

Ideas taken from roadmap.sh [expense-tracker-cli](https://roadmap.sh/projects/expense-tracker) project