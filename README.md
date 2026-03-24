# Expense Manager — Spring Boot + Maven + HTML/CSS/JS

A full-featured personal expense management application built with **Spring Boot 3**, **Maven**, **H2/MySQL**, and a plain **HTML/CSS/JavaScript** frontend.

---

## Features

| Module | Features |
|--------|----------|
| **Dashboard** | Income/expense summary, trend chart, donut chart, budget alerts, recent transactions |
| **Transactions** | Add, edit, delete, search, filter by type/category/date/keyword, paginate, sort |
| **Budgets** | Set monthly limits per category, live progress bars with warning/danger thresholds |
| **Recurring** | Weekly / monthly / yearly recurring items, one-click apply, auto-advance due date |
| **Reports** | Monthly bar chart, savings-rate chart, category breakdown, top spending days, payment methods |
| **Categories** | Create custom categories with icon, color, and type |
| **Export** | CSV and Excel (xlsx) download |
| **Scheduled jobs** | Auto-apply recurring transactions daily at 8 AM |
| **REST API** | Full CRUD, filter, summary, report, export endpoints |

---

## Tech Stack

- **Backend**: Spring Boot 3.2, Spring Data JPA, Spring Validation, Lombok
- **Database**: H2 (dev, in-memory) / MySQL (prod)
- **Export**: Apache POI (Excel), OpenCSV
- **Frontend**: HTML5, CSS3, Vanilla JS, Chart.js 4
- **Build**: Maven 3.6+

---

## Getting Started

### Prerequisites
- Java 17+
- Maven 3.6+
- IntelliJ IDEA (recommended)

### Run in IntelliJ IDEA

1. **Open project**: File → Open → select the `expense-manager` folder
2. IntelliJ will auto-detect the Maven project and download dependencies
3. Open `src/main/java/com/expensemanager/ExpenseManagerApplication.java`
4. Click the green ▶ Run button, or press `Shift+F10`
5. Open browser: **http://localhost:8080**

### Run from Terminal

```bash
cd expense-manager
mvn spring-boot:run
```

Or build a jar:

```bash
mvn clean package
java -jar target/expense-manager-1.0.0.jar
```

---

## H2 Console (Dev)

Access the embedded H2 database at: **http://localhost:8080/h2-console**

- JDBC URL: `jdbc:h2:mem:expensedb`
- Username: `sa`
- Password: *(empty)*

---

## Switch to MySQL (Production)

1. Open `src/main/resources/application.properties`
2. Comment out the H2 block
3. Uncomment and fill in the MySQL block:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/expensedb?useSSL=false&serverTimezone=UTC
spring.datasource.username=your_user
spring.datasource.password=your_password
spring.jpa.database-platform=org.hibernate.dialect.MySQL8Dialect
spring.jpa.hibernate.ddl-auto=update
```

4. Add MySQL connector dependency in `pom.xml` (already present, just uncomment it)
5. Create the database: `CREATE DATABASE expensedb;`

---

## API Endpoints

### Transactions
| Method | Path | Description |
|--------|------|-------------|
| GET | `/api/transactions` | List (filter by type, category, dates, keyword) |
| POST | `/api/transactions` | Create |
| PUT | `/api/transactions/{id}` | Update |
| DELETE | `/api/transactions/{id}` | Delete |
| GET | `/api/transactions/summary` | Summary totals for period |
| GET | `/api/transactions/report` | Full report data |
| GET | `/api/transactions/recent?limit=5` | Recent transactions |
| GET | `/api/transactions/category-expenses` | Expenses per category |

### Budgets
| Method | Path | Description |
|--------|------|-------------|
| GET | `/api/budgets?month=2026-03` | All budgets with live spend |
| POST | `/api/budgets` | Set/update budget |
| DELETE | `/api/budgets/{id}` | Delete budget |

### Recurring
| Method | Path | Description |
|--------|------|-------------|
| GET | `/api/recurring` | List all active |
| POST | `/api/recurring` | Create |
| POST | `/api/recurring/{id}/apply` | Apply & advance date |
| DELETE | `/api/recurring/{id}` | Delete |

### Categories
| Method | Path | Description |
|--------|------|-------------|
| GET | `/api/categories` | All categories |
| POST | `/api/categories` | Create |
| PUT | `/api/categories/{id}` | Update |
| DELETE | `/api/categories/{id}` | Delete |

### Export
| Method | Path | Description |
|--------|------|-------------|
| GET | `/api/export/csv` | Download CSV |
| GET | `/api/export/excel` | Download XLSX |

---

## Project Structure

```
expense-manager/
├── pom.xml
└── src/
    ├── main/
    │   ├── java/com/expensemanager/
    │   │   ├── ExpenseManagerApplication.java
    │   │   ├── config/
    │   │   │   ├── DataSeeder.java
    │   │   │   ├── GlobalExceptionHandler.java
    │   │   │   └── WebConfig.java
    │   │   ├── controller/
    │   │   │   ├── BudgetController.java
    │   │   │   ├── CategoryController.java
    │   │   │   ├── ExportController.java
    │   │   │   ├── RecurringTransactionController.java
    │   │   │   └── TransactionController.java
    │   │   ├── dto/
    │   │   │   ├── ApiResponse.java
    │   │   │   ├── BudgetDTO.java
    │   │   │   ├── RecurringTransactionDTO.java
    │   │   │   ├── SummaryDTO.java
    │   │   │   └── TransactionDTO.java
    │   │   ├── model/
    │   │   │   ├── Budget.java
    │   │   │   ├── Category.java
    │   │   │   ├── RecurringTransaction.java
    │   │   │   └── Transaction.java
    │   │   ├── repository/
    │   │   │   ├── BudgetRepository.java
    │   │   │   ├── CategoryRepository.java
    │   │   │   ├── RecurringTransactionRepository.java
    │   │   │   └── TransactionRepository.java
    │   │   └── service/
    │   │       ├── BudgetService.java
    │   │       ├── CategoryService.java
    │   │       ├── ExportService.java
    │   │       ├── RecurringTransactionService.java
    │   │       └── TransactionService.java
    │   └── resources/
    │       ├── application.properties
    │       └── static/
    │           ├── index.html
    │           ├── css/style.css
    │           └── js/
    │               ├── api.js
    │               ├── app.js
    │               └── charts.js
    └── test/
        └── java/com/expensemanager/
            └── ExpenseManagerApplicationTests.java
```

---

## Sample Data

The app seeds sample data on first startup: 3 months of transactions, budgets for 7 categories, and 3 recurring templates — so you see real charts immediately.

---

## License
MIT
