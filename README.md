# LedgerPro

## 🎥 Demo

Watch the project walkthrough on YouTube:

[![Watch the demo](https://img.youtube.com/vi/squgKS-IO1E/maxresdefault.jpg)](https://youtu.be/squgKS-IO1E)

Direct link: https://youtu.be/squgKS-IO1E

---

A simple **double-entry bookkeeping** web application built with **Java Servlets, JSP, JDBC, Maven, and PostgreSQL**.

LedgerPro records every financial transaction as a **debit and credit pair**, following standard accounting principles. Instead of storing account balances, balances are calculated directly from the transaction ledger, ensuring they always remain consistent with the recorded entries.

## Features

* Double-entry bookkeeping system
* Record transactions as debit and credit entries
* Automatic account balance calculation from the ledger
* Account management
* PostgreSQL database integration
* Java Servlet + JSP MVC architecture
* JDBC-based data access
* Maven build system

## Tech Stack

* Java
* Jakarta Servlets (Tomcat 10/11)
* JSP
* JDBC
* PostgreSQL
* Maven
* HTML
* CSS

## Tomcat Compatibility

This project targets **Tomcat 10/11**, which uses the **Jakarta EE** (`jakarta.servlet.*`) API.

If you're using **Tomcat 9 or earlier**, replace the `jakarta.*` imports in the servlet classes and the Jakarta dependencies in `pom.xml` with their older `javax.servlet.*` and JSTL equivalents.

## Setup

### 1. Create the database

```bash
createdb ledgerpro
psql -d ledgerpro -f db/schema.sql
```

### 2. Configure the database

Open:

```text
src/main/java/com/ledgerpro/util/DBConnection.java
```

Update the PostgreSQL username and password if they differ from the default:

```text
Username: postgres
Password: postgres
```

### 3. Build the project

```bash
mvn clean package
```

### 4. Deploy

Copy the generated WAR file:

```text
target/ledgerpro.war
```

into your Tomcat `webapps` directory.

### 5. Run

Open your browser:

```text
http://localhost:8080/ledgerpro/
```

## Project Structure

```text
src/
├── model/        # Account and Transaction classes
├── dao/          # Database access layer
├── servlet/      # Request handling and business logic
└── webapp/       # JSP views

db/
└── schema.sql    # Database schema and starter accounts
```

## How Double-Entry Bookkeeping Works

Every transaction affects two accounts:

* One account is **debited**
* One account is **credited**

LedgerPro stores transaction entries instead of maintaining account balances. Whenever a balance is needed, it is calculated by summing all related debit and credit entries in the ledger.

This approach mirrors real-world accounting systems and ensures balances always stay synchronized with transaction history.

## License

This project is available for learning, experimentation, and portfolio purposes.
