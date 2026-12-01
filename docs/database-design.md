# Database design

The schema uses InnoDB tables in `library_management_system`.

| Entity | Purpose | Relationships |
|---|---|---|
| `users` | Application login identities; passwords are BCrypt hashes | Referenced by `activity_logs` |
| `books` | Catalogue entries and available/total copy counts | Referenced by `borrow_transactions` |
| `members` | Registered library members and active status | Referenced by `borrow_transactions` |
| `borrow_transactions` | Issue and return history, calculated fine, and payment state | Links one member and one book; referenced by `fine_payments` |
| `fine_payments` | Recorded payments against returned transactions | Links one borrowing transaction |
| `activity_logs` | Optional user-attributed application activity | Links to `users` |

Foreign keys use restrictive deletion where history must remain intact. A book's currently borrowed copies are derived as `quantity - available_quantity`; edits preserve that count and cannot reduce total stock below it. Issuing and returning use JDBC transactions so the loan row and inventory count are committed or rolled back together. Overdue status is derived at query time from `status = 'ISSUED'` and `due_date < CURRENT_DATE`, so returned books are never marked overdue.

`database/schema.sql` creates the database and tables. `database/sample_data.sql` contains optional sample books and members. It intentionally does not insert a default user or password; create the initial admin using `com.library.util.AdminSetup`.
