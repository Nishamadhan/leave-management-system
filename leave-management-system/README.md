# Employee Leave Management System

A console application built with **Java, JDBC and MySQL**. Employees apply for leave, managers approve or reject requests, and SQL reports summarise leave by department.

## Features
- Add departments and employees
- Apply for leave with date and balance validation
- Approve or reject requests (approval deducts the balance inside a transaction)
- Department-wise and employee-wise leave reports using JOIN, GROUP BY and HAVING

## Database (3 tables)
| Table | Purpose |
|---|---|
| `departments` | Department names |
| `employees` | Employee details, department (FK) and leave balance (default 12) |
| `leave_requests` | Leave applications with status PENDING / APPROVED / REJECTED |

## Tech
Java 17+, JDBC, MySQL 8, Git. No frameworks.

## Setup
1. Install JDK 17+ and MySQL 8.
2. Download the MySQL Connector/J `.jar` and place it in the `lib/` folder.
3. In MySQL, run `sql/schema.sql`, then optionally `sql/sample_data.sql`.
4. Copy `config/db.properties.example` to `config/db.properties` and enter your MySQL password.
5. Compile and run from the project root (Windows):
   ```
   javac -cp "lib/*" -d out src/*.java
   java -cp "out;lib/*" Main
   ```

## Project structure
```
src/      Java source (Main, DAO classes, DBConnection)
sql/      schema, sample data, report queries
config/   db.properties.example (real db.properties is git-ignored)
lib/      MySQL Connector/J jar
```
