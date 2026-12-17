package com.example.servicebooking;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

public final class BookingDao {
    private static final Path CONFIG_FILE = Path.of("db.properties");

    /**
     * Opens a MySQL connection using the settings in db.properties (kept out of Git).
     * The credentials are never hard-coded in the source.
     */
    private Connection connect() throws SQLException {
        Properties config = new Properties();
        if (!Files.isRegularFile(CONFIG_FILE)) {
            throw new SQLException("Missing db.properties in the project folder. "
                    + "Copy db.properties.example to db.properties and enter your MySQL user and password.");
        }
        try (InputStream in = Files.newInputStream(CONFIG_FILE)) {
            config.load(in);
        } catch (IOException exception) {
            throw new SQLException("Could not read db.properties.", exception);
        }

        String url = "jdbc:mysql://" + config.getProperty("db.host", "localhost")
                + ":" + config.getProperty("db.port", "3306")
                + "/" + config.getProperty("db.name", "service_booking")
                + "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";

        Connection connection = DriverManager.getConnection(
                url,
                config.getProperty("db.user", "root"),
                config.getProperty("db.password", ""));
        try (PreparedStatement statement = connection.prepareStatement("""
                CREATE TABLE IF NOT EXISTS service_bookings (
                    booking_id INT AUTO_INCREMENT PRIMARY KEY,
                    customer_id VARCHAR(20) NOT NULL,
                    customer_name VARCHAR(100) NOT NULL,
                    phone_number VARCHAR(20) NOT NULL,
                    vehicle_registration VARCHAR(20) NOT NULL,
                    vehicle_model VARCHAR(100) NOT NULL,
                    service_type VARCHAR(50) NOT NULL,
                    appointment_date DATE NOT NULL,
                    appointment_time VARCHAR(10) NOT NULL
                )
                """)) {
            statement.execute();
        } catch (SQLException | RuntimeException exception) {
            try {
                connection.close();
            } catch (SQLException closeException) {
                exception.addSuppressed(closeException);
            }
            throw exception;
        }
        return connection;
    }

    public void insert(Booking booking) throws SQLException {
        String sql = """
                INSERT INTO service_bookings (
                    customer_id, customer_name, phone_number, vehicle_registration,
                    vehicle_model, service_type, appointment_date, appointment_time
                ) VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                """;

        try (Connection connection = connect();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, booking.getCustomerId());
            statement.setString(2, booking.getCustomerName());
            statement.setString(3, booking.getPhoneNumber());
            statement.setString(4, booking.getVehicleRegistration());
            statement.setString(5, booking.getVehicleModel());
            statement.setString(6, booking.getServiceType());
            statement.setDate(7, java.sql.Date.valueOf(booking.getAppointmentDate()));
            statement.setString(8, booking.getAppointmentTime().toString());
            statement.executeUpdate();
        }
    }

    public List<Booking> findAll() throws SQLException {
        String sql = """
                SELECT booking_id, customer_id, customer_name, phone_number,
                       vehicle_registration, vehicle_model, service_type,
                       appointment_date, appointment_time
                FROM service_bookings
                ORDER BY appointment_date, appointment_time, booking_id
                """;
        List<Booking> bookings = new ArrayList<>();

        try (Connection connection = connect();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet results = statement.executeQuery()) {
            while (results.next()) {
                bookings.add(new Booking(
                        results.getInt("booking_id"),
                        results.getString("customer_id"),
                        results.getString("customer_name"),
                        results.getString("phone_number"),
                        results.getString("vehicle_registration"),
                        results.getString("vehicle_model"),
                        results.getString("service_type"),
                        results.getDate("appointment_date").toLocalDate(),
                        LocalTime.parse(results.getString("appointment_time"))));
            }
        }
        return bookings;
    }
}
