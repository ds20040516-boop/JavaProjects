# Expense Tracker CLI

A zero-dependency command-line expense tracker built in Java. It stores expenses and monthly budgets in local files, validates user input, warns when monthly spending exceeds a set budget, and exports records to CSV.

## Features

- Add, update, delete, and list expenses from the command line
- Filter listed expenses by category (`--category`)
- View total expenses or filter summaries by a specific month of the current year (`--month`)
- Set monthly spending budgets and display a warning when spending exceeds the limit
- Export all recorded expenses to a CSV file
- Exact decimal arithmetic using `BigDecimal` to avoid floating-point rounding errors
- Local persistence using plain files (`expenses.json` and `budgets.txt`) with no external libraries

## Project Structure

```text
ExpenseTracker/
├── Expense.java            # Data model with JSON and CSV formatting helpers
├── ExpenseStore.java       # File I/O for expenses.json, budgets.txt, and CSV export
├── ExpenseTrackerApp.java  # CLI argument parsing, validation, and commands
└── README.md
```

## Prerequisites

- Java Development Kit (JDK 17 or newer recommended)

## Compile and Run

Open a terminal inside the `ExpenseTracker` folder and compile all source files:

```powershell
javac *.java
```

Run commands using `java ExpenseTrackerApp <command> [flags]`.

## Usage

### Add an Expense

`--category` is optional and defaults to `General`.

```powershell
java ExpenseTrackerApp add --description "Lunch" --amount 20 --category "Food"
# Expense added successfully (ID: 1)

java ExpenseTrackerApp add --description "Dinner" --amount 10 --category "Food"
# Expense added successfully (ID: 2)
```

### List Expenses

```powershell
java ExpenseTrackerApp list
# ID   Date         Description        Amount     Category
# 1    2026-12-25   Lunch              $20        Food
# 2    2026-12-25   Dinner             $10        Food
```

Filter by category:

```powershell
java ExpenseTrackerApp list --category "Food"
```

### Update an Expense

Pass `--id` and at least one field (`--description`, `--amount`, or `--category`):

```powershell
java ExpenseTrackerApp update --id 1 --amount 25
# Expense updated successfully (ID: 1)
```

### Delete an Expense

```powershell
java ExpenseTrackerApp delete --id 2
# Expense deleted successfully
```

### View Summary

View the overall total or filter by month (`1`–`12`) for the current year:

```powershell
java ExpenseTrackerApp summary
# Total expenses: $25

java ExpenseTrackerApp summary --month 12
# Total expenses for December: $25
```

### Set a Monthly Budget

When adding or updating an expense pushes that month's total above the limit, the CLI prints a warning message.

```powershell
java ExpenseTrackerApp budget --month 12 --amount 20
# Budget for December set to $20
```

### Export to CSV

`--file` is optional and defaults to `expenses.csv`.

```powershell
java ExpenseTrackerApp export --file expenses.csv
```

## Recommended `.gitignore`

Keep compiled bytecode and local runtime data files out of Git:

```gitignore
*.class
expenses.json
budgets.txt
expenses.csv
```
