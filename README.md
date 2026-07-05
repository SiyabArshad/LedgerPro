# LedgerPro

A simple double-entry ledger app built with Java Servlets, JSP, and PostgreSQL.

You record transactions as a debit + credit pair (like real accounting), and account balances are calculated automatically from those entries.

## A note on Tomcat versions

This project targets **Tomcat 10/11**, which run Jakarta EE (`jakarta.servlet.*` package).
If you're on Tomcat 9 or older, you're on the old `javax.servlet.*` API instead — swap the
`jakarta.*` imports in the servlet classes and the `jakarta.*` dependencies in `pom.xml` back
to their `javax`/old-JSTL equivalents.

## Setup

1. Create the database:
```
createdb ledgerpro
psql -d ledgerpro -f db/schema.sql
```

2. Open `src/main/java/com/ledgerpro/util/DBConnection.java` and update the username/password if yours are different from `postgres` / `postgres`.

3. Build the project:
```
mvn clean package
```

4. Take the file `target/ledgerpro.war` and drop it into Tomcat's `webapps` folder.

5. Open your browser:
```
http://localhost:8080/ledgerpro/
```

## What's inside

- `model/` – Account and Transaction classes (plain data)
- `dao/` – all the database queries live here
- `servlet/` – handles requests, talks to the DAO, forwards to JSP
- `webapp/*.jsp` – the actual pages
- `db/schema.sql` – creates the tables and adds a few starter accounts

## How the accounting part works

Every transaction has a debit account and a credit account. Instead of storing a "balance" number on each account (which can get out of sync), the balance is calculated every time by adding up all the transactions. This is basically how real bookkeeping works.
