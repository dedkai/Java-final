# Service Booking System

A JavaFX 25 desktop application for booking vehicle servicing and viewing saved bookings. Bookings are stored in a **MySQL** database (managed with MySQL Workbench) through JDBC. The project is built and run manually in Eclipse with JDK 25 and JavaFX 25. **No Maven or Gradle is used.**

**No passwords or credentials are stored in the source code or in Git.** The database login is read at runtime from a local `db.properties` file that is excluded by `.gitignore`.

The project folder is `ServiceBookingSystem`; rename it if your instructor requires a different naming convention.

## Requirements

- JDK 25 (Eclipse 2025-12 or newer is needed for JDK 25 support)
- JavaFX 25 SDK for your operating system: https://gluonhq.com/products/javafx/
- MySQL Server and MySQL Workbench
- MySQL Connector/J 9.7.0 (`mysql-connector-j-9.7.0.jar`): https://dev.mysql.com/downloads/connector/j/ (choose "Platform Independent", then unzip)

## Setup

### 1. Create the database (MySQL Workbench)

1. Connect to your local MySQL server.
2. Choose File > Open SQL Script and open `database/schema.sql`.
3. Click the lightning-bolt button to run it.

This creates the `service_booking` database and the `service_bookings` table. (The application also runs `CREATE TABLE IF NOT EXISTS` on connect, but the database itself must exist.)

### 2. Add your database login

In the **project root** (the folder that contains `.project`, `.classpath` and `src`; this is the same folder as `data` and `bin`), copy `db.properties.example` to a new file named exactly `db.properties` and edit it:

```
db.host=localhost
db.port=3306
db.name=service_booking
db.user=root
db.password=YOUR_PASSWORD
```

Notes:
- The file name must be `db.properties`, not `db.properties.txt`. Turn on "File name extensions" in File Explorer to check.
- Use the same user and password you use in MySQL Workbench. Do not add quotes or spaces around the values.
- `db.properties` is git-ignored, so your password is never uploaded.

### 3. Add the MySQL driver

1. Copy `mysql-connector-j-9.7.0.jar` into the project's `lib/` folder.
2. In Eclipse: right-click the project > Properties > Java Build Path > Libraries.
3. Select the **Classpath** node (not Modulepath) > Add JARs... and choose `lib/mysql-connector-j-9.7.0.jar`.

### 4. Import into Eclipse

1. File > Import > General > Existing Projects into Workspace, then select the project folder.
2. Make sure Eclipse uses JDK 25: Window > Preferences > Java > Installed JREs.
3. Project > Properties > Java Compiler: compliance 25.
4. Press F5 on the project to refresh it.

### 5. Run in Eclipse

Run `com.example.servicebooking.Launcher` (not `BookingApp` directly) using a run configuration with these VM arguments:

1. Run > Run Configurations > Java Application > New Configuration.
2. Main tab: Project `ServiceBookingSystem`, Main class `com.example.servicebooking.Launcher`.
3. Arguments tab > VM arguments (use the path to your own JavaFX SDK `lib` folder):

```
--module-path "C:\path\to\javafx-sdk-25.0.5\lib" --add-modules javafx.controls --enable-native-access=javafx.graphics
```

4. Dependencies tab: make sure nothing unrelated (for example another MySQL jar) is listed under **Modulepath Entries**. A stray module-path entry replaces the JavaFX path and causes "Module javafx.controls not found".
5. Click Apply, then Run.

The Linux JavaFX jars bundled in `lib/javafx/` are only used for compiling. On Windows and macOS the JavaFX SDK on the module path provides the runtime. A ready-made configuration, `ServiceBookingSystem (JavaFX SDK).launch`, is included and prompts for the SDK path.

### Command line (optional)

- Linux x86_64: `./run-linux.sh`
- Windows: `set "JAVAFX_HOME=C:\javafx-sdk-25"` then `run-windows.bat`

Both scripts compile with `javac --release 25` and need no build tool. The MySQL jar must be at `lib/mysql-connector-j-9.7.0.jar`, and the working directory must contain `db.properties`.

## Features

- `BorderPane` root layout with the booking form arranged in a `GridPane`.
- Booking form covers all database fields except the generated booking ID.
- **Book Service** validates required fields, text lengths, phone number (7 to 15 digits), vehicle registration characters, appointment date (typed dates are also checked), a 24-hour `HH:mm` time, and rejects dates earlier than today, before inserting.
- **View Bookings** loads saved records into the `TableView`.
- INSERT and SELECT use `PreparedStatement`; JDBC resources are closed with try-with-resources. No SQL is built from user input.
- `BookingDatabaseTask` implements `Runnable`; each database action runs on a background `Thread` started with `start()`. All UI updates use `Platform.runLater()`.
- Database failures, missing configuration, and unexpected runtime errors are reported in a dialog; the application does not terminate.

## Project map

```text
ServiceBookingSystem/
├── database/schema.sql              MySQL script (run in Workbench)
├── db.properties.example            template for the local db.properties
├── lib/
│   ├── javafx/                      JavaFX jars (compile-time)
│   └── mysql-connector-j-9.7.0.jar  MySQL JDBC driver (you add this)
├── src/main/java/com/example/servicebooking/
│   ├── Booking.java                 data model
│   ├── BookingApp.java              JavaFX UI, validation, event handlers
│   ├── BookingDao.java              JDBC: connection, INSERT, SELECT
│   ├── BookingDatabaseTask.java     Runnable for background database work
│   └── Launcher.java                IDE entry point
├── run-linux.sh, run-windows.bat
└── REQUIREMENTS_CHECKLIST.md        assignment requirements mapped to code
```

## Troubleshooting

| Message | Cause and fix |
|---|---|
| "Missing db.properties in the project folder" | The file is in the wrong folder or named `db.properties.txt`. It belongs in the project root next to `.project`. |
| "Access denied for user" | The user or password in `db.properties` does not match your MySQL login. |
| "No suitable driver" | The MySQL jar is not on the **Classpath** in Java Build Path. |
| "Unknown database 'service_booking'" | Run `database/schema.sql` in MySQL Workbench. |
| "Communications link failure" | The MySQL server is not running, or the host/port in `db.properties` is wrong. |
| "Module javafx.controls not found" | The `--module-path` VM argument is wrong, or another entry in the run configuration's Modulepath is overriding it. |
| "JavaFX runtime components are missing" | Run `Launcher`, not `BookingApp`. |

## Git submission

```sh
git init
git add .
git commit -m "Service Booking System"
git remote add origin <your-repo-url>
git push -u origin main
```

Check the staged files before pushing: `db.properties` must not be included. The repository should contain the source code, `database/schema.sql`, `db.properties.example`, and this README. Give your instructor access to the repository.

## Demo guide

1. Run the application. Point out the `BorderPane` root and the `GridPane` form in `BookingApp.start()` and `createForm()`.
2. Fill every field (phone with 7 to 15 digits, a registration of letters/digits/spaces/hyphens, a date of today or later, and a time such as `14:30`) and click **Book Service**. The row appears in the table.
3. Open MySQL Workbench and run `SELECT * FROM service_bookings;` to show the row in the database. Click **View Bookings** to reload the saved rows.
4. Show validation: leave a field blank, enter a bad phone number, pick a past date, or enter the time `25:00`.
5. In `BookingDao`, show the `?` placeholders in each `PreparedStatement`, the try-with-resources blocks, and that no SQL is concatenated from user input.
6. In `BookingDatabaseTask`, show the `Runnable`. In `BookingApp.startTask()`, show the `Thread` created and started with `start()`. Show `Platform.runLater()` being used to update the interface.
7. In `BookingApp`, explain field validation, the user-facing error dialogs, and the date and time checks.
