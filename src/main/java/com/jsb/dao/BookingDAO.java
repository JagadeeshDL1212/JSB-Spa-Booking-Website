
package com.jsb.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;

import com.jsb.model.BookingHistory;
import com.jsb.util.DBConnection;

public class BookingDAO {

    // CREATE BOOKING
    public boolean createBooking(int clientId, int therapyId,
            int slotId, double price) {

        String therapySql =
                "SELECT therapy_id FROM therapies " +
                "WHERE therapy_id=? AND is_active=1";

       
        		String slotSql =
        	    "SELECT therapy_id, slot_date, start_time, status " +
        	    "FROM slots WHERE slot_id=? FOR UPDATE";

        String insertSql =
                "INSERT INTO bookings " +
                "(client_id, therapy_id, slot_id, booked_price, status) " +
                "VALUES (?, ?, ?, ?, 'CONFIRMED')";

        String updateSlotSql =
                "UPDATE slots SET status='BOOKED' " +
                "WHERE slot_id=? AND status='AVAILABLE'";

        try (Connection con = DBConnection.getConnection()) {

            con.setAutoCommit(false);

            try {

                // Check whether therapy is active
                try (PreparedStatement ps =
                        con.prepareStatement(therapySql)) {

                    ps.setInt(1, therapyId);

                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            con.rollback();
                            return false;
                        }
                    }
                }

                // Lock and check selected slot
                LocalDate slotDate;
                LocalTime startTime;

                try (PreparedStatement ps =
                        con.prepareStatement(slotSql)) {

                    ps.setInt(1, slotId);

                    try (ResultSet rs = ps.executeQuery()) {

                        if (!rs.next()) {
                            con.rollback();
                            return false;
                        }
                        int slotTherapyId = rs.getInt("therapy_id");

                        if (slotTherapyId != therapyId) {
                            con.rollback();
                            return false;
                        }

                        slotDate = rs.getDate("slot_date").toLocalDate();
                        startTime = rs.getTime("start_time").toLocalTime();

                        if (!"AVAILABLE".equals(rs.getString("status"))) {
                            con.rollback();
                            return false;
                        }
                    }
                }

                // Validate booking date
                LocalDate today = LocalDate.now();

                LocalDate nextMonth = today.plusMonths(1);

                LocalDate lastDate = nextMonth.withDayOfMonth(
                        nextMonth.lengthOfMonth()
                );

                if (slotDate.isBefore(today)
                        || slotDate.isAfter(lastDate)
                        || slotDate.getDayOfWeek() == DayOfWeek.SUNDAY) {

                    con.rollback();
                    return false;
                }

                // Prevent past-time booking
                LocalDateTime selectedDateTime =
                        LocalDateTime.of(slotDate, startTime);

                if (selectedDateTime.isBefore(LocalDateTime.now())) {
                    con.rollback();
                    return false;
                }

                // Insert booking
                try (PreparedStatement ps =
                        con.prepareStatement(insertSql)) {

                    ps.setInt(1, clientId);
                    ps.setInt(2, therapyId);
                    ps.setInt(3, slotId);
                    ps.setDouble(4, price);

                    ps.executeUpdate();
                }

                // Mark slot as booked
                try (PreparedStatement ps =
                        con.prepareStatement(updateSlotSql)) {

                    ps.setInt(1, slotId);

                    if (ps.executeUpdate() != 1) {
                        con.rollback();
                        return false;
                    }
                }

                con.commit();
                return true;

            } catch (Exception e) {
                con.rollback();
                System.out.println("Booking Error: " + e.getMessage());
                return false;
            }

        } catch (Exception e) {
            System.out.println("Database Error: " + e.getMessage());
            return false;
        }
    }


    // CANCEL BOOKING
    public boolean cancelBooking(int bookingId, int clientId) {

        String selectSql =
                "SELECT slot_id, status FROM bookings " +
                "WHERE booking_id=? AND client_id=? FOR UPDATE";

        String cancelSql =
                "UPDATE bookings SET status='CANCELLED' " +
                "WHERE booking_id=? AND client_id=? AND status='CONFIRMED'";

        String slotSql =
                "UPDATE slots SET status='AVAILABLE' WHERE slot_id=?";

        try (Connection con = DBConnection.getConnection()) {

            con.setAutoCommit(false);

            try {

                int slotId;

                // Check booking ownership and status
                try (PreparedStatement ps =
                        con.prepareStatement(selectSql)) {

                    ps.setInt(1, bookingId);
                    ps.setInt(2, clientId);

                    try (ResultSet rs = ps.executeQuery()) {

                        if (!rs.next()
                                || !"CONFIRMED".equals(rs.getString("status"))) {

                            con.rollback();
                            return false;
                        }

                        slotId = rs.getInt("slot_id");
                    }
                }

                // Cancel booking
                try (PreparedStatement ps =
                        con.prepareStatement(cancelSql)) {

                    ps.setInt(1, bookingId);
                    ps.setInt(2, clientId);

                    if (ps.executeUpdate() != 1) {
                        con.rollback();
                        return false;
                    }
                }

                // Release the slot
                try (PreparedStatement ps =
                        con.prepareStatement(slotSql)) {

                    ps.setInt(1, slotId);
                    ps.executeUpdate();
                }

                con.commit();
                return true;

            } catch (Exception e) {
                con.rollback();
                System.out.println("Cancellation Error: " + e.getMessage());
                return false;
            }

        } catch (Exception e) {
            System.out.println("Database Error: " + e.getMessage());
            return false;
        }
    }


    // CONSOLE BOOKING HISTORY
    public void getBookingHistory(int clientId) {

        String sql =
                "SELECT b.booking_id, t.therapy_name, " +
                "th.name AS therapist_name, s.slot_date, " +
                "s.start_time, s.end_time, b.status, b.booked_price " +
                "FROM bookings b " +
                "JOIN therapies t ON b.therapy_id = t.therapy_id " +
                "JOIN slots s ON b.slot_id = s.slot_id " +
                "JOIN therapists th ON s.therapist_id = th.therapist_id " +
                "WHERE b.client_id = ? " +
                "ORDER BY b.booking_date DESC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, clientId);

            try (ResultSet rs = ps.executeQuery()) {

                System.out.println("\n========== BOOKING HISTORY ==========");

                if (!rs.isBeforeFirst()) {
                    System.out.println("No booking history found.");
                    return;
                }

                while (rs.next()) {

                    System.out.println("-------------------------------------");

                    System.out.println("Booking ID    : "
                            + rs.getInt("booking_id"));

                    System.out.println("Therapy       : "
                            + rs.getString("therapy_name"));

                    System.out.println("Therapist     : "
                            + rs.getString("therapist_name"));

                    System.out.println("Date          : "
                            + rs.getDate("slot_date"));

                    System.out.println("Time          : "
                            + rs.getTime("start_time")
                            + " - " + rs.getTime("end_time"));

                    System.out.println("Status        : "
                            + rs.getString("status"));

                    System.out.println("Price         : Rs. "
                            + rs.getDouble("booked_price"));
                }

                System.out.println("-------------------------------------");
            }

        } catch (Exception e) {
            System.out.println("History Error: " + e.getMessage());
        }
    }


   // JAVAFX BOOKING HISTORY
    public ArrayList<BookingHistory> getBookingHistoryList(int clientId) {

        ArrayList<BookingHistory> historyList = new ArrayList<>();

        String sql =
                "SELECT b.booking_id, t.therapy_name, " +
                "th.name AS therapist_name, s.slot_date, " +
                "s.start_time, s.end_time, b.status, b.booked_price " +
                "FROM bookings b " +
                "JOIN therapies t ON b.therapy_id = t.therapy_id " +
                "JOIN slots s ON b.slot_id = s.slot_id " +
                "JOIN therapists th ON s.therapist_id = th.therapist_id " +
                "WHERE b.client_id = ? " +
                "ORDER BY b.booking_date DESC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, clientId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    BookingHistory history = new BookingHistory(
                            rs.getInt("booking_id"),
                            rs.getString("therapy_name"),
                            rs.getString("therapist_name"),
                            rs.getDate("slot_date").toLocalDate(),
                            rs.getTime("start_time").toLocalTime(),
                            rs.getTime("end_time").toLocalTime(),
                            rs.getString("status"),
                            rs.getDouble("booked_price")
                    );

                    historyList.add(history);
                }
            }

        } catch (Exception e) {
            System.out.println("History Error: " + e.getMessage());
        }

        return historyList;
    }
}
 