package com.example.servicebooking;

import javafx.application.Platform;

import java.sql.SQLException;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;

public final class BookingDatabaseTask implements Runnable {
    private enum Operation {
        INSERT,
        LOAD
    }

    private final Operation operation;
    private final Booking booking;
    private final BookingDao dao;
    private final Runnable onInserted;
    private final Consumer<List<Booking>> onLoaded;
    private final Consumer<Exception> onFailure;

    private BookingDatabaseTask(
            Operation operation,
            Booking booking,
            BookingDao dao,
            Runnable onInserted,
            Consumer<List<Booking>> onLoaded,
            Consumer<Exception> onFailure) {
        this.operation = operation;
        this.booking = booking;
        this.dao = Objects.requireNonNull(dao);
        this.onInserted = onInserted;
        this.onLoaded = onLoaded;
        this.onFailure = Objects.requireNonNull(onFailure);
    }

    public static BookingDatabaseTask insert(
            Booking booking,
            BookingDao dao,
            Runnable onInserted,
            Consumer<Exception> onFailure) {
        return new BookingDatabaseTask(
                Operation.INSERT,
                Objects.requireNonNull(booking),
                dao,
                Objects.requireNonNull(onInserted),
                null,
                onFailure);
    }

    public static BookingDatabaseTask load(
            BookingDao dao,
            Consumer<List<Booking>> onLoaded,
            Consumer<Exception> onFailure) {
        return new BookingDatabaseTask(
                Operation.LOAD,
                null,
                dao,
                null,
                Objects.requireNonNull(onLoaded),
                onFailure);
    }

    @Override
    public void run() {
        try {
            if (operation == Operation.INSERT) {
                dao.insert(booking);
                Platform.runLater(onInserted);
            } else {
                List<Booking> bookings = dao.findAll();
                Platform.runLater(() -> onLoaded.accept(bookings));
            }
        } catch (SQLException | RuntimeException exception) {
            Platform.runLater(() -> onFailure.accept(exception));
        }
    }
}
