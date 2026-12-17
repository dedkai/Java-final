# Service Booking System

JavaFX 25 desktop app for booking vehicle servicing and viewing saved bookings. Uses SQLite via JDBC
(`data/service-bookings.db` is created automatically). **No Maven or Gradle.** No passwords or credentials anywhere.

The project folder is `ServiceBookingSystem`; rename it if your instructor requires a different naming convention.

## Requirements
- **JDK 25** (JDK 23+ is the minimum JavaFX 25 supports). Eclipse needs a version that supports your JDK (Eclipse 2025-12 or newer for JDK 25).
- Bundled in `lib/`: SQLite JDBC 3.55.0.0 and JavaFX 25.0.5 **Linux x86_64** jars.
- **Windows / macOS:** install the JavaFX 25 SDK from https://gluonhq.com/products/javafx/ (see "Windows/macOS" below).

## Run in Eclipse
1. Make sure Eclipse uses JDK 25: Window > Preferences > Java > Installed JREs.
2. File > Import > General > **Existing Projects into Workspace** > select this folder > Finish.
3. Right-click the project > Properties > Java Compiler: compliance 25 (or "Use compliance from execution environment").
4. Right-click `Launcher.java` > **Run As > Java Application**.
   (Run `Launcher`, not `BookingApp`: an `Application` subclass started directly from the classpath fails with "JavaFX runtime components are missing".)

### Windows/macOS
Option A (recommended): Run > Run Configurations > **ServiceBookingSystem (JavaFX SDK)** > Run. It asks for the SDK `lib` folder
(e.g. `C:/javafx-sdk-25/lib`) and passes `--module-path ... --add-modules javafx.controls`.
Option B: replace the three jars in `lib/javafx/` with the `win`/`mac` JavaFX 25.0.5 jars of the same modules and keep the same file names.

## Run from the command line
- Linux x86_64: `./run-linux.sh`
- Windows: `set "JAVAFX_HOME=C:\javafx-sdk-25"` then `run-windows.bat`
Both scripts compile with `javac --release 25` and need no build tool.

## Database
`database/schema.sql` holds the SQL script (table `service_bookings`). The app also runs `CREATE TABLE IF NOT EXISTS`
the first time it connects, so no manual setup is needed.

## Project map
```
ServiceBookingSystem/
├── database/schema.sql
├── lib/ (sqlite-jdbc jar, javafx/ jars)
├── src/main/java/com/example/servicebooking/
│   ├── Booking.java              model
│   ├── BookingApp.java           JavaFX UI (BorderPane + GridPane), validation, event handlers
│   ├── BookingDao.java           JDBC (PreparedStatement, try-with-resources)
│   ├── BookingDatabaseTask.java  Runnable for background DB work
│   └── Launcher.java             IDE entry point
├── run-linux.sh, run-windows.bat
└── REQUIREMENTS_CHECKLIST.md
```

## Git submission
```sh
git init
git add .
git commit -m "Service Booking System"
git remote add origin <your-repo-url>
git push -u origin main
```
Make the repository accessible to your instructor. `.gitignore` already excludes `bin/`, `build/` and `data/*.db`.

## Demo guide
1. Run the app; point out the `BorderPane` root and the `GridPane` form in `BookingApp.start()` / `createForm()`.
2. Fill every field (phone with 7-15 digits, registration up to 20 letters/digits/spaces/hyphens, date today or later, time like `14:30`) and click **Book Service**; the row appears in the table.
3. Click **View Bookings** to reload saved rows. Try blank fields, a bad phone, a past date, or time `25:00` to show validation messages.
4. `BookingDao`: `?` placeholders in `PreparedStatement`, try-with-resources, no SQL string concatenation.
5. `BookingDatabaseTask`: implements `Runnable`; `BookingApp.startTask()` creates a `Thread` and calls `start()`; results go back through `Platform.runLater()`.
