# JDBC Library Management System

A Java 17 desktop library system built with Swing, JDBC, and MySQL. It provides catalogue and member management, secure sign-in, book circulation, overdue fine handling, database-backed reporting, and CSV export.

## Features

- Admin and librarian sign-in with BCrypt password hashes and password change.
- Administrators can create librarian accounts from Settings; librarians cannot access account creation.
- Book and member CRUD, search, category and availability filtering, and input validation.
- Transaction-safe issue and return operations, duplicate-loan prevention, configurable loan limit, and 14-day loan period.
- Automatic overdue status and ₹5 per overdue day fine calculation.
- Fine payment records, live dashboard metrics, borrowing history, overdue search, and CSV reports.
- Prepared statements, foreign keys, transactional database updates, and application logging.

## Technology

- Java 17
- Swing
- JDBC with MySQL Connector/J
- MySQL 8+
- Maven
- JUnit 5

## Setup

1. Install a JDK 17+ distribution, Maven 3.9+, and MySQL 8+.
2. Create the tables by running `database/schema.sql` in MySQL:

   ```sh
   mysql -u root -p < database/schema.sql
   ```

3. Configure the application connection. Use environment variables (recommended):

   **PowerShell**
   ```powershell
   $env:LIBRARY_DB_URL = "jdbc:mysql://localhost:3306/library_management_system?serverTimezone=UTC"
   $env:LIBRARY_DB_USER = "your_mysql_user"
   $env:LIBRARY_DB_PASSWORD = "your_mysql_password"
   ```

   Or copy `src/main/resources/application.properties.example` to
   `src/main/resources/application.properties` and set `db.url`, `db.username`,
   and `db.password`. The real properties file is ignored by Git.

4. Optionally add example catalogue and member records:

   ```sh
   mysql -u root -p library_management_system < database/sample_data.sql
   ```

5. Create the first administrator interactively; the password is not shipped in source or SQL:

   ```sh
   mvn -q compile exec:java -Dexec.mainClass=com.library.util.AdminSetup
   ```

   Run this command in a terminal that supports Java's `Console` API. Choose a username and a password of at least 10 characters.

   For example, use these values:

   ```
   Admin username: rehan
   Admin password (10+ characters): Rehan12345678
   Confirm password: Rehan12345678
   ```

6. Launch the desktop application:

   ```sh
   mvn clean test
   mvn exec:java
   ```

   Sign in with the administrator credentials created in step 5. No default credentials exist.

## Configuration

| Environment variable | Default / purpose |
|---|---|
| `LIBRARY_DB_URL` | Defaults to local MySQL `library_management_system` |
| `LIBRARY_DB_USER` | MySQL account used by JDBC |
| `LIBRARY_DB_PASSWORD` | Password for the JDBC MySQL account |
| `LIBRARY_BORROW_LIMIT` | Maximum active loans per member; defaults to `5` |

The JDBC user should be granted only the privileges required on `library_management_system`. The administrator account used to sign into the application is separate from the MySQL account.

## Architecture

`com.library.ui` contains Swing screens. UI actions call service classes, which perform validation and delegate persistence to DAO interfaces and JDBC implementations. Models are plain Java records. `DatabaseConnection` and `DatabaseConfig` centralize JDBC configuration. All user-supplied SQL values use `PreparedStatement`.

## Database

See [database-design.md](docs/database-design.md) for entities and relationships. Schema and optional records are in `database/`.

## Tests

`mvn test` runs isolated service utility tests for password hashing, input validation, and fine calculation. Running the application and database integration flows requires a configured MySQL server; the repository does not include credentials or an embedded/fake database.

## Screenshots

Add screenshots to `docs/screenshots/` after running the application against your own database.

## Future improvements

- Add paginated catalogue and transaction views for very large installations.
- Add role and librarian account administration, plus configurable loan periods and fine rates.
- Add automated MySQL integration tests using a disposable test database.

## Author

Add your name and portfolio links here.

Suggested GitHub topics: `java`, `jdbc`, `mysql`, `java-swing`, `library-management-system`, `database-management`, `maven`, `core-java`, `crud-application`, `desktop-application`.
