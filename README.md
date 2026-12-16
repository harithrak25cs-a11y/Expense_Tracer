# Expenses Tracker

A Java-based application designed to record, organize, and track daily expenses efficiently. Built with Maven and connected to a relational database for persistent storage.

## Features
* **Add Expenses:** Record new transactions with amount, category, date, and description.
* **View & Filter:** List recorded expenses and track spending by category or date.
* **Update & Delete:** Modify or remove existing expense entries.
* **Database Integration:** Stores all expense records securely using JDBC.

## Tech Stack
* **Language:** Java
* **Build Tool:** Maven (`pom.xml`)
* **Database:** MySQL / JDBC
* **IDE:** IntelliJ IDEA

## Project Structure
```text
Expense_Tracer/
├── src/                  # Java source files
├── pom.xml               # Maven dependencies and build configuration
└── README.md             # Project documentation
```

## Setup & Installation

### 1. Clone the Repository
```bash
git clone https://github.com<your-username>/Expense_Tracer.git
cd Expense_Tracer
```

### 2. Configure Database Connection
*(Note: Database credentials are excluded from this repository for security.)*
1. Create a local database (e.g., `expense_tracker_db`) and set up the required expense tables.
2. Add your database connection class/properties file with your local URL, username, and password.

### 3. Build and Run
1. Open the project folder in **IntelliJ IDEA**.
2. Allow Maven to download the required dependencies from `pom.xml`.
3. Run the `Main` class to launch the application.

## Future Improvements
* Export expense reports to CSV or PDF
* Add monthly budget limits and spending alerts
* Visualize category-wise spending with charts
