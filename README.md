# ReTech

ReTech is a JavaFX desktop application for customer, repair, spare-part, allocation, invoice, payment, history, and reporting workflows.

## Requirements

- JDK 21
- Maven 3.8 or later
- MySQL 8 or later


## Database setup

Run `database/retech_db.sql` using MySQL Workbench or the MySQL command-line client to create the database and its tables. The script is intended for a fresh database; it does not replace existing tables or include user accounts or customer records.

The application connects to `jdbc:mysql://localhost:3306/retech_db` by default. Configure `RETECH_DB_URL`, `RETECH_DB_USER`, and `RETECH_DB_PASSWORD` as environment variables if your database settings differ. These settings are for the MySQL connection, not the application login.

## Create a demo account

In an interactive terminal in the project directory, run:

```sh
mvn compile exec:java -Dexec.mainClass=com.retech.CreateUser
```

Enter a username, role (`ADMIN` or `USER`) and a four-digit PIN when prompted. Password input is hidden. The PIN is stored as a BCrypt hash. Use this account to sign in. The current four-digit PIN requirement is for demonstration and is not suitable for production use. Roles are stored but role-based access restrictions are not yet implemented.

## Run

```sh
mvn javafx:run
```
