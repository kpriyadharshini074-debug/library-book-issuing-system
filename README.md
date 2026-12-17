# Library Book Issuing Management System

Desktop library desk built with Java Swing and MySQL. Administrators sign in, manage the catalogue and student register, issue copies, and record returns. Every module reads and writes the `library_db` database through JDBC.

## What you can do

- Sign in as an administrator, or leave the application from the login screen.
- See total book titles, books currently issued, available copies, and registered students.
- Add, search, update, and delete books. Search matches book ID, title, or author.
- Register, update, and delete students (ID, name, department, contact, and email).
- Issue a book to a student with an issue date and a due date. Copies that are already out cannot be issued, and the available count drops by one.
- Return a selected loan. The available count goes back up, and the issue and return history remains on screen.

## Requirements

- JDK 17 (or any JDK 8 or newer)
- MySQL or MariaDB, such as the MySQL service in XAMPP
- The JDBC driver already stored at `lib/mysql-connector-j-8.0.33.jar`

## 1. Start MySQL

Open the XAMPP Control Panel and start **MySQL**.

## 2. Create the database

**phpMyAdmin**

1. Open [http://localhost/phpmyadmin](http://localhost/phpmyadmin).
2. Use the Import tab.
3. Choose `database/library_db.sql` and run it.

**Command line**

```bat
C:\xampp\mysql\bin\mysql.exe -u root < "database\library_db.sql"
```

Run that command from this project folder. If the root account has a password, add `-p`.

The script creates `library_db`, the `users`, `books`, `students`, and `issues` tables, an administrator account, and a small set of books and students so the desk is ready to use.

## 3. Database login

XAMPP’s default account is user `root` with an empty password. Those values are in `config/db.properties`. Edit that file if your server uses another user, password, host, or port.

## 4. Compile and run

From this folder:

```bat
compile.bat
run.bat
```

`compile.bat` writes class files into `out`. `run.bat` starts the window. Both scripts look for a JDK on `PATH`, and also for `tools\jdk\bin` if you unpack a JDK there.

## Sign in

| Username | Password |
| --- | --- |
| admin | admin123 |

Use **Exit** on the login screen to close the program. **Log out** on the dashboard returns to the login screen.

## How issuing and returns stay correct

- Issuing a book checks that a copy is available, then reduces `books.available` by one in the same database transaction.
- The same student cannot hold two open loans of the same title.
- Returning a book sets the return date, marks the loan `Returned`, and increases the available count without going past the total quantity.
- A book or student with loan history is kept, so the history table stays intact. Delete is refused with a clear message in that case.
- If you lower a book’s quantity, it cannot drop below the number of copies that are still out.

## Project layout

```
config/db.properties          Database host, user, and password
database/library_db.sql       Schema and starter records
lib/                          MySQL JDBC driver
src/library/Main.java         Application entry
src/library/db                JDBC connection
src/library/model             Book, student, issue, and dashboard data
src/library/dao               Database operations
src/library/ui                Login, dashboard, and module screens
src/library/util              Validation, dates, dialogs, and theme
compile.bat
run.bat
```

## Troubleshooting

- **Cannot reach the library database.** MySQL is stopped, or `library_db` has not been imported.
- **MySQL JDBC driver not found.** Keep `lib/mysql-connector-j-8.0.33.jar` in place and compile again.
- **Access denied.** Update `db.user` and `db.password` in `config/db.properties`.
- **javac is not recognized.** Install a JDK and open a new terminal, or place the JDK in `tools\jdk`.
