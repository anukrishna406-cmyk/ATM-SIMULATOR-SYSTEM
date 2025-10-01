# 🏦 Secure ATM Simulator (Java & MySQL)

[![GitHub language count](https://img.shields.io/github/languages/count/anukrishna406-cmyk/ATM-SIMULATOR-SYSTEM)](https://github.com/anukrishna406-cmyk/ATM-SIMULATOR-SYSTEM)
[![GitHub top language](https://img.shields.io/github/languages/top/anukrishna406-cmyk/ATM-SIMULATOR-SYSTEM)](https://github.com/anukrishna406-cmyk/ATM-SIMULATOR-SYSTEM)
[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](https://opensource.org/licenses/MIT)

## 🎯 Project Goal: Robust 3-Tier Architecture

This project is a high-fidelity **Automated Teller Machine (ATM) Simulator** focused on demonstrating the integrity and security of a modern financial system.

Our primary aim was to successfully implement a robust **Three-Tier Architecture**, strictly separating the:
1.  **Presentation Layer** (Java Swing UI)
2.  **Business Logic Layer** (`AccountManager.java` - decoupled rules)
3.  **Data Layer** (MySQL Persistence)

This separation ensures the application is highly **modular, scalable, and secure** against direct database manipulation.

---

## ✨ Key Features & Functionality

This simulator provides a full suite of core banking services, designed with transactional safety as the priority.

### 🛡️ Critical Security Features
| Feature | Implementation Detail |
| :--- | :--- |
| **Brute-Force Defense** | Locks the card for **10 minutes** after **5 consecutive failed PIN attempts**. |
| **Transactional Audit** | Every action (Login/Withdrawal/Failure) is recorded in a secure `transactions` table for auditing. |
| **Data Integrity** | Utilizes database transactions (Commit/Rollback logic) to prevent data corruption during updates. |

### 💰 Core Banking Services
* **Cash Withdrawal:** Real-time debiting with enforcement of daily withdrawal limits and balance checks.
* **Cash Deposit:** Instant crediting to the linked account.
* **Balance Inquiry:** Retrieves the current account balance from the database.
* **PIN Management:** Allows authenticated users to securely update their PIN.
* **Service Request:** Logs non-transactional requests (e.g., new cheque book) for banking follow-up.

---

## 🛠️ Technology Stack

| Component | Technology | Role in Project |
| :--- | :--- | :--- |
| **Backend/Logic** | **Java SE 17+** | Handles all business rules (`AccountManager`) and application flow. |
| **Database** | **MySQL Server** | Provides persistent, reliable storage for account and transaction data. |
| **Connectivity** | **JDBC** | Java Database Connectivity API for managing connections and queries. |
| **User Interface** | **Java Swing** | Used to create the graphical, form-based ATM terminal interface. |

---

## 🚀 Quick Start & Testing

### Test Credentials
| Card Number | PIN | Balance | Notes |
| :--- | :--- | :--- | :--- |
| `1234567890` | `1234` | `25000.50` | Use this for successful logins and transactions. |

### Running the Project
1.  **Database Setup:** Ensure your MySQL server is running and execute the `db_init_script.sql` to create the schema and seed initial data.
2.  **Configuration:** Update the `URL`, `USER`, and `PASSWORD` variables in `DBConnection.java` to match your local MySQL credentials.
3.  **Execution:** Run the main class (typically `ATMLoginUI.java`) to launch the application.
