# Pharmacy Management System

A robust, secure, and highly maintainable Desktop Application built in Java to manage pharmacy operations. This project handles user authentication, inventory management, billing, and automated stock/expiry alerts.

This repository is the result of a **complete architectural refactoring** of a legacy prototype. The goal was to eliminate technical debt (23 critical bugs, 8 code smells) and apply enterprise-grade software engineering principles.

---

## Table of Contents
1. [Key Features](#-key-features)
2. [Architecture & Design](#-architecture--design)
3. [Security & Reliability](#-security--reliability)
4. [Testing (TDD)](#-testing-tdd)
5. [Technology Stack](#-technology-stack)
6. [Getting Started](#-getting-started)
7. [Project Structure](#-project-structure)

---

## Key Features
*   **Role-Based Access Control:** Distinct dashboards for `Admin` and `Pharmacist`.
*   **Inventory Management:** Full CRUD (Create, Read, Update, Delete) for medicines with strict date and numeric validation.
*   **Smart Billing System:** Generates bills, calculates totals, handles multiple payment modes, and automatically deducts stock safely.
*   **Automated Exports:** Generates invoices instantly in **PDF** and **CSV** formats upon checkout.
*   **Expiry & Low Stock Alerts:** Automatically alerts the pharmacist upon login if medicines are expired, expiring soon, or running low on stock.

---

## Architecture & Design

The application follows a strict **N-Tier Layered Architecture** to ensure the separation of concerns:

1.  **Presentation Layer (`view`):** Java Swing UI. Only handles user interaction.
2.  **Business Logic Layer (`service`):** Contains the core rules (`SalesService`, `ExpiryService`).
3.  **Data Access Layer (`dao`):** Implements the Data Access Object pattern to isolate SQL queries (`UserDAO`, `MedicineDAO`, `BillDAO`).
4.  **Data Transfer Objects (`model`):** Pure Java objects (`User`, `Medicine`, `CartItem`).
5.  **Cross-Cutting (`util`):** Validators, hashing, date parsing, and navigation.

**Applied Design Patterns:**
*   **DAO Pattern:** Decouples database logic from the UI.
*   **Factory Pattern (`DAOFactory`):** Centralizes object creation (Dependency Inversion).
*   **Strategy Pattern (`BillExporter`):** Allows adding new export formats (e.g., JSON) without modifying existing code (Open/Closed Principle).
*   **Mediator Pattern (`NavigationManager`):** Centralizes screen routing and session management.
*   **Template Method (`BaseDashboard`):** Shares common Logout/Exit logic between dashboards.

---

## Security & Reliability

*   **SQL Injection Prevention:** 100% of database queries use `PreparedStatement` with parameterized queries (`?`).
*   **Password Hashing:** Passwords are never stored in plain text. A custom `PasswordHasher` implements **PBKDF2WithHmacSHA256** (120,000 iterations, 16-byte salt).
*   **Transaction Management (ACID):** The checkout process (updating stock + inserting the bill) is wrapped in a single SQL transaction. If one fails, the other is rolled back.
*   **Strict Date Parsing:** Utilizes `ResolverStyle.STRICT` to reject impossible dates (e.g., `2025-02-30`).
*   **Resource Management:** All JDBC connections use `try-with-resources` to prevent memory leaks.
*   **Configuration Security:** Database credentials are externalized in a `config.properties` file, which is excluded from Git tracking.

---

## Testing (TDD)

The project was developed following **Test-Driven Development (TDD)** principles. 
*   **52 JUnit 5 Tests** covering the entire core logic.
*   **Red-Green-Refactor Cycle:** Tests were intentionally failed first to reveal bugs (e.g., date parsing issues), then the code was corrected until all tests passed.
*   **Isolated DAO Testing:** Database integration tests only run if the `DB_URL` environment variable points to a database containing the word `test` (preventing accidental deletion of production data).


### Ensure your test database is configured
