
package com.jsb.dao;

import java.util.ArrayList;

import com.jsb.model.BookingHistory;

public class BookingApiDAO {

    private final BookingDAO bookingDAO = new BookingDAO();
    private final TherapyDAO therapyDAO = new TherapyDAO();

    // CREATE WEBSITE BOOKING
    // Returns null when successful, otherwise an error message.
    public String createBooking(int clientId, int therapyId, int slotId) {

        double price = therapyDAO.getTherapyPrice(therapyId);

        if (price <= 0) {
            return "Invalid therapy or therapy price.";
        }

        boolean success = bookingDAO.createBooking(
                clientId,
                therapyId,
                slotId,
                price
        );

        if (!success) {
            return "Booking failed. Please check therapy and slot availability.";
        }

        return null;
    }

    // GET CUSTOMER BOOKING HISTORY
    public ArrayList<BookingHistory> getHistory(int clientId) {

        return bookingDAO.getBookingHistoryList(clientId);
    }

    // CANCEL WEBSITE BOOKING
    public String cancelBooking(int bookingId, int clientId) {

        boolean success = bookingDAO.cancelBooking(bookingId, clientId);

        if (!success) {
            return "Cancellation failed. Please check your booking.";
        }

        return null;
    }
}
