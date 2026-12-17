package com.example.servicebooking;

import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.regex.Pattern;

public final class BookingApp extends Application {
    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm");
    private static final Pattern PHONE_PATTERN =
            Pattern.compile("^[+0-9() .-]{7,20}$");
    private static final Pattern REGISTRATION_PATTERN =
            Pattern.compile("^[A-Za-z0-9][A-Za-z0-9 -]{0,19}$");

    private final BookingDao dao = new BookingDao();
    private final TextField customerIdField = new TextField();
    private final TextField customerNameField = new TextField();
    private final TextField phoneField = new TextField();
    private final TextField registrationField = new TextField();
    private final TextField vehicleModelField = new TextField();
    private final ComboBox<String> serviceTypeBox = new ComboBox<>();
    private final DatePicker appointmentDatePicker = new DatePicker();
    private final TextField appointmentTimeField = new TextField();
    private final Button bookButton = new Button("Book Service");
    private final Button viewButton = new Button("View Bookings");
    private final Label statusLabel = new Label("Ready");
    private final TableView<Booking> bookingsTable = new TableView<>();

    @Override
    public void start(Stage stage) {
        // Safety net: an unexpected error on any thread is shown to the user instead of silently dying.
        Thread.setDefaultUncaughtExceptionHandler((thread, error) -> javafx.application.Platform.runLater(() ->
                showMessage(Alert.AlertType.ERROR, "Unexpected error",
                        "Something went wrong, but the application is still running.\n\n" + error)));

        BorderPane root = new BorderPane();
        root.setPadding(new Insets(16));

        Label heading = new Label("Vehicle Service Booking");
        heading.setStyle("-fx-font-size: 22px; -fx-font-weight: bold;");
        root.setTop(heading);
        BorderPane.setMargin(heading, new Insets(0, 0, 14, 0));

        configureFields();
        GridPane form = createForm();
        configureTable();

        VBox content = new VBox(14, form, new Label("Saved bookings"), bookingsTable);
        VBox.setVgrow(bookingsTable, Priority.ALWAYS);
        root.setCenter(content);

        bookButton.setOnAction(event -> bookService());
        viewButton.setOnAction(event -> viewBookings());
        root.setBottom(new VBox(10, new javafx.scene.layout.HBox(10, bookButton, viewButton), statusLabel));
        BorderPane.setMargin(root.getBottom(), new Insets(14, 0, 0, 0));

        stage.setTitle("Service Booking System");
        stage.setScene(new Scene(root, 1100, 700));
        stage.show();
    }

    private void configureFields() {
        customerIdField.setPromptText("e.g. CUST-1001");
        customerNameField.setPromptText("Customer name");
        phoneField.setPromptText("Phone number");
        registrationField.setPromptText("Vehicle registration");
        vehicleModelField.setPromptText("Make and model");
        serviceTypeBox.setItems(FXCollections.observableArrayList(
                "Oil Change", "General Service", "Brake Service", "Tire Service",
                "Engine Diagnostic", "Other"));
        serviceTypeBox.setPromptText("Select service");
        appointmentDatePicker.setValue(LocalDate.now());
        appointmentTimeField.setPromptText("HH:mm (24-hour)");
    }

    private GridPane createForm() {
        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(10);
        grid.addRow(0, new Label("Customer ID"), customerIdField,
                new Label("Customer name"), customerNameField);
        grid.addRow(1, new Label("Phone number"), phoneField,
                new Label("Vehicle registration"), registrationField);
        grid.addRow(2, new Label("Vehicle model"), vehicleModelField,
                new Label("Service type"), serviceTypeBox);
        grid.addRow(3, new Label("Appointment date"), appointmentDatePicker,
                new Label("Appointment time"), appointmentTimeField);
        for (int row = 0; row < 4; row++) {
            grid.getChildren().get(row * 4 + 1).setStyle("-fx-pref-width: 230px;");
            grid.getChildren().get(row * 4 + 3).setStyle("-fx-pref-width: 230px;");
        }
        return grid;
    }

    private void configureTable() {
        addColumn("Booking ID", "bookingId", 80);
        addColumn("Customer ID", "customerId", 100);
        addColumn("Customer", "customerName", 140);
        addColumn("Phone", "phoneNumber", 120);
        addColumn("Registration", "vehicleRegistration", 120);
        addColumn("Vehicle", "vehicleModel", 140);
        addColumn("Service", "serviceType", 130);
        addColumn("Date", "appointmentDate", 110);
        addColumn("Time", "appointmentTime", 80);
        bookingsTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        bookingsTable.setPlaceholder(new Label("Choose View Bookings to load saved records."));
    }

    private void addColumn(String title, String property, double width) {
        TableColumn<Booking, Object> column = new TableColumn<>(title);
        column.setCellValueFactory(new PropertyValueFactory<>(property));
        column.setPrefWidth(width);
        bookingsTable.getColumns().add(column);
    }

    private void bookService() {
        try {
            Booking booking = validateForm();
            setBusy(true, "Saving booking...");
            startTask(BookingDatabaseTask.insert(
                    booking,
                    dao,
                    () -> {
                        setBusy(false, "Booking saved.");
                        clearForm();
                        viewBookings();
                    },
                    this::handleDatabaseFailure));
        } catch (IllegalArgumentException exception) {
            showMessage(Alert.AlertType.WARNING, "Check booking details", exception.getMessage());
        } catch (RuntimeException exception) {
            showMessage(Alert.AlertType.ERROR, "Unexpected error", exception.getMessage());
        }
    }

    private Booking validateForm() {
        String customerId = customerIdField.getText().trim();
        String customerName = customerNameField.getText().trim();
        String phone = phoneField.getText().trim();
        String registration = registrationField.getText().trim();
        String vehicleModel = vehicleModelField.getText().trim();
        String serviceType = serviceTypeBox.getValue();
        LocalDate appointmentDate = readAppointmentDate();
        String appointmentTimeText = appointmentTimeField.getText().trim();

        if (customerId.isEmpty() || customerName.isEmpty() || phone.isEmpty()
                || registration.isEmpty() || vehicleModel.isEmpty()
                || serviceType == null || appointmentDate == null || appointmentTimeText.isEmpty()) {
            throw new IllegalArgumentException("Complete every field before booking.");
        }
        if (customerId.length() > 20 || customerName.length() > 100
                || vehicleModel.length() > 100 || serviceType.length() > 50) {
            throw new IllegalArgumentException("One or more text fields exceed the database field limit.");
        }
        if (!PHONE_PATTERN.matcher(phone).matches()
                || phone.chars().filter(Character::isDigit).count() < 7
                || phone.chars().filter(Character::isDigit).count() > 15) {
            throw new IllegalArgumentException("Enter a valid phone number with 7 to 15 digits.");
        }
        if (!REGISTRATION_PATTERN.matcher(registration).matches()) {
            throw new IllegalArgumentException(
                    "Vehicle registration must be 1 to 20 letters, digits, spaces, or hyphens.");
        }
        if (appointmentDate.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("Appointment date cannot be earlier than today.");
        }

        LocalTime appointmentTime;
        try {
            appointmentTime = LocalTime.parse(appointmentTimeText, TIME_FORMAT);
        } catch (DateTimeParseException exception) {
            throw new IllegalArgumentException("Enter appointment time in 24-hour HH:mm format, e.g. 14:30.");
        }

        return new Booking(
                0, customerId, customerName, phone, registration, vehicleModel,
                serviceType, appointmentDate, appointmentTime);
    }

    /** Reads the DatePicker, also checking text typed by hand (the picker silently ignores bad text). */
    private LocalDate readAppointmentDate() {
        String typed = appointmentDatePicker.getEditor().getText();
        if (typed == null || typed.trim().isEmpty()) {
            return null;
        }
        try {
            LocalDate parsed = appointmentDatePicker.getConverter().fromString(typed.trim());
            if (parsed == null) {
                throw new IllegalArgumentException("Appointment date is missing or invalid.");
            }
            appointmentDatePicker.setValue(parsed);
            return parsed;
        } catch (DateTimeParseException exception) {
            throw new IllegalArgumentException(
                    "Appointment date is invalid. Pick a date from the calendar or type it like " + LocalDate.now() + ".");
        }
    }

    private void viewBookings() {
        setBusy(true, "Loading bookings...");
        startTask(BookingDatabaseTask.load(
                dao,
                this::showBookings,
                this::handleDatabaseFailure));
    }

    private void showBookings(List<Booking> bookings) {
        bookingsTable.setItems(FXCollections.observableArrayList(bookings));
        setBusy(false, "Loaded " + bookings.size() + " booking(s).");
    }

    private void handleDatabaseFailure(Exception exception) {
        setBusy(false, "Database operation failed.");
        showMessage(Alert.AlertType.ERROR, "Database error",
                "The booking could not be completed. Check that MySQL is running, db.properties has the right login,\n"
                        + "and the MySQL Connector/J jar is on the classpath.\n\n"
                        + exception.getMessage());
    }

    private void startTask(BookingDatabaseTask task) {
        try {
            Thread thread = new Thread(task, "booking-database-worker");
            thread.setDaemon(true);
            thread.start();
        } catch (RuntimeException exception) {
            setBusy(false, "Could not start the database operation.");
            showMessage(Alert.AlertType.ERROR, "Unexpected error",
                    "Could not start the background operation.\n\n" + exception.getMessage());
        }
    }

    private void setBusy(boolean busy, String message) {
        bookButton.setDisable(busy);
        viewButton.setDisable(busy);
        statusLabel.setText(message);
    }

    private void clearForm() {
        customerIdField.clear();
        customerNameField.clear();
        phoneField.clear();
        registrationField.clear();
        vehicleModelField.clear();
        serviceTypeBox.getSelectionModel().clearSelection();
        appointmentDatePicker.setValue(LocalDate.now());
        appointmentTimeField.clear();
    }

    private void showMessage(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message == null ? "An unexpected error occurred." : message);
        alert.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
