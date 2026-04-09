# Library Management System (JavaFX + Oracle 21c XE)

Java 17 + JavaFX 17 desktop application that connects to an Oracle 21c Express Edition database (Docker) and supports book/member management, issue/return via stored procedures, overdue tracking, and simple analytics.

## Prerequisites

- Java **17**
- Maven **3.9+**
- Docker (Oracle XE 21c container running)

## Oracle DB connection used by the app

- **Host**: `localhost`
- **Port**: `1521`
- **Service**: `XEPDB1`
- **Username**: `system`
- **Password**: `root123`
- **JDBC URL**: `jdbc:oracle:thin:@localhost:1521/XEPDB1`

## Database setup

1. Start Oracle XE 21c in Docker (ensure `1521` is published and `XEPDB1` is accessible).
2. Run your schema script (per your note): `library_oracle.sql`.

### Notes on sequences (Oracle-style auto-increment)

This app inserts new `Book` and `Member` rows using:

- `seq_book.NEXTVAL`
- `seq_member.NEXTVAL`

If your `library_oracle.sql` uses different sequence names (or uses triggers/IDENTITY instead), update the SQL in:

- `src/main/java/dao/LibraryDAO.java`

## Build and run

From the project folder:

```bash
cd librarymgmt
mvn javafx:run
```

## Package as a JAR

Build:

```bash
mvn -DskipTests package
```

The built artifact will be in `target/`. For a fully self-contained distribution (including JavaFX runtime), consider packaging via `jlink`/`jpackage` as a follow-up step.

