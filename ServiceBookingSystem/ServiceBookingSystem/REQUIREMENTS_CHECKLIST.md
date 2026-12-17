# Assignment checklist -> where it is implemented

| Requirement | Where |
|---|---|
| JDBC connection | `BookingDao.connect()` (`DriverManager.getConnection`, `jdbc:sqlite:data/service-bookings.db`) |
| Fields match the spec table | `schema.sql`, `BookingDao.connect()`, `Booking.java` |
| INSERT on **Book Service** click | `BookingApp.bookService()` -> `BookingDatabaseTask.insert` -> `BookingDao.insert()` |
| SELECT / display on **View Bookings** click | `BookingApp.viewBookings()` -> `BookingDatabaseTask.load` -> `BookingDao.findAll()` -> `TableView` |
| `PreparedStatement` for INSERT and SELECT | `BookingDao.insert()`, `BookingDao.findAll()` |
| try-with-resources | `Connection`, `PreparedStatement`, `ResultSet` in `BookingDao` |
| No SQL built from user input | all SQL is constant text with `?` placeholders |
| `setOnAction()` event handling | `BookingApp.start()`: `bookButton.setOnAction`, `viewButton.setOnAction` |
| Validation: blank fields | `BookingApp.validateForm()` |
| Validation: phone / registration | `PHONE_PATTERN` (7-15 digits), `REGISTRATION_PATTERN` |
| Validation: missing/invalid date & time | `readAppointmentDate()` (also catches hand-typed bad dates), `LocalTime.parse` with `HH:mm` |
| Date earlier than today rejected | `validateForm()` |
| DB connection failures / SQL exceptions | `catch (SQLException ...)` in `BookingDatabaseTask.run()` -> `handleDatabaseFailure()` alert |
| Unexpected runtime errors | `RuntimeException` caught in `bookService()` and `BookingDatabaseTask.run()`; default uncaught-exception handler in `start()` |
| Friendly messages, no crash | `showMessage()` alerts + status label |
| Separate `Runnable` class | `BookingDatabaseTask implements Runnable` |
| Thread started with `start()` | `BookingApp.startTask()` (never calls `run()` directly) |
| UI stays responsive | DB work runs on `booking-database-worker` thread; buttons disabled while busy |
| `Platform.runLater()` for UI updates | `BookingDatabaseTask.run()` for success and failure callbacks |
| `BorderPane` + `GridPane` | `BookingApp.start()` (root) and `createForm()` |
| No Maven/Gradle, JDK 25 + JavaFX 25 manual | plain `javac`/Eclipse build path, jars in `lib/` |
| SQL script + setup instructions, no credentials | `database/schema.sql`, `README.md` |
