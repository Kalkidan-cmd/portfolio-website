# Pharmacy UI

A desktop pharmacy management application built with **Java 21**, **JavaFX 21**, and **Maven**.

It provides separate workflows for:
- **Users**: browse medicines, buy available stock, and view purchase history.
- **Admins**: manage medicine inventory, users, orders, reports, and system settings.

## Features

- Login and registration screens
- Role-based access (`USER` and `ADMIN`)
- User dashboard with:
  - Medicine browsing and purchase flow
  - Purchase history tracking
  - Profile/settings updates
- Admin dashboard with:
  - Medicine CRUD (add, update, delete)
  - User management (create, update, delete)
  - Orders overview
  - Report generation and export
  - Admin settings (theme, alerts, backups, password update)
- Report export to:
  - `.pdf`
  - `.xls` (Spreadsheet XML format)

## Tech Stack

- Java 21
- JavaFX 21.0.7
- Maven

## Prerequisites

- JDK 21 installed
- Maven 3.9+ installed
- MySQL Server running

Check versions:

```bash
java -version
mvn -version
```

## Run the Project

1. Update MySQL credentials in `src/main/resources/database.properties`
2. Start your MySQL server
3. From the project root run:

```bash
mvn clean javafx:run
```

The main class is configured in `pom.xml` as:

`com.pharmacy.app/com.pharmacy.app.PharmacyApplication`

## Default Admin Account

A seeded admin account is available from `UserStore`:

- Email: `admin@pharmacy.com`
- Password: `Admin@123`
- Role: `ADMIN`

## Database Configuration

The app now uses **MySQL**.

Default config file:

`src/main/resources/database.properties`

Supported overrides:

- Environment variables: `PHARMACY_DB_URL`, `PHARMACY_DB_USER`, `PHARMACY_DB_PASSWORD`
- JVM properties: `-Dpharmacy.db.url=... -Dpharmacy.db.user=... -Dpharmacy.db.password=...`

Tables are created automatically on startup:

- `users`
- `medicines`
- `purchases`

If the database starts empty, the app seeds the default admin account and starter medicines automatically.

## Project Structure

```text
src/main/java/com/pharmacy/app
  PharmacyApplication.java      # JavaFX app entry point
  AuthView.java                 # Login/registration UI
  DashboardShell.java           # User/Admin dashboard screens
  ReportExporter.java           # PDF/XLS report export
  UserRole.java                 # USER, ADMIN roles

src/main/java/com/pharmacy/app/auth
  User.java                     # User model with password hashing
  UserStore.java                # MySQL-backed user store + auth

src/main/java/com/pharmacy/app/model
  Medicine.java                 # Medicine model
  MedicineStore.java            # MySQL-backed medicine inventory
  Purchase.java                 # Purchase model

src/main/java/com/pharmacy/app/db
  DatabaseManager.java          # JDBC connection + schema bootstrap
  DatabaseSeeder.java           # Default seed data

src/main/resources/styles
  app.css                       # Application styling

src/main/resources
  database.properties           # MySQL connection settings
```

## Build

To compile without running:

```bash
mvn clean compile
```

To package:

```bash
mvn clean package
```
