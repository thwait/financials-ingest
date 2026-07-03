# Financials Ingest

A small Java/Spring Boot tool that ingests monthly credit card CSV exports into a local SQLite database. Built as a weekend project to learn Java, Spring Data JPA, and Maven.

## What it does

Each month I download a transaction CSV from my credit card provider. This app:

1. Opens a file picker so you can select the CSV
2. Determines which account it belongs to based on the filename
3. Parses the rows and inserts them into a `transactions` table
4. Skips duplicates automatically (based on date, description, amount, type, and account)

It only writes data. A separate app (not in this repo) handles reading and visualizing the ledger.

## Stack

- Java 21
- Spring Boot 4 / Spring Data JPA
- SQLite (via sqlite-jdbc + Hibernate community dialects)
- Lombok
- opencsv

## Schema

```sql
CREATE TABLE IF NOT EXISTS transactions (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    transaction_date TEXT NOT NULL,
    post_date TEXT,
    description TEXT NOT NULL,
    amount REAL NOT NULL,
    category TEXT,
    type TEXT,
    memo TEXT DEFAULT NULL,
    account_source TEXT NOT NULL,
    inserted_at TEXT DEFAULT CURRENT_TIMESTAMP,

    UNIQUE(transaction_date, description, amount, type, account_source)
);
```

The unique constraint means re-running the same CSV twice, or ingesting overlapping date ranges across two exports, won't create duplicate rows. It will miss the rare case of two identical purchases (same merchant, amount, and type) on the same day. That's an accepted tradeoff for a low stakes, low dollar edge case.

## Setup

1. Clone this repo
2. Make sure a SQLite database exists at `../data/financials.db` (relative to this project) with the `transactions` table created
3. Copy `config.example.yml` to `config.yml` and fill in your own account mappings (see below)
4. Run `mvn clean install`

## Config

`config.yml` holds local settings not committed to the repo, mainly the mapping from filename substrings to account names. Copy `config.example.yml` to get started:

```yaml
account-mappings:
  mappings:
    chase1234: chase_freedom_unlimited
    chase5678: chase_prime_visa
```

The key is a substring to match against the CSV filename (case insensitive), the value is the `account_source` stored in the database. Add a new entry here whenever you add a card, no code changes needed.

## Usage

```bash
mvn spring-boot:run
```

This opens a file picker. Select a CSV export and the app will ingest it, printing a summary of rows inserted and duplicates skipped.

Account source is determined by matching the filename against `config.yml`. If no mapping matches, ingestion fails with an error rather than guessing.

## Notes

This is a personal project, not meant to generalize to every credit card CSV format out there. Column names are currently hardcoded to match Chase's export format.