
package com.jsb.model;

import java.sql.Timestamp;

public class Booking {

    private int bookingId;
    private int clientId;
    private int therapyId;
    private int slotId;
    private Timestamp bookingDate;
    private String status;
    private double bookedPrice;

    public Booking(int bookingId, int clientId,
                   int therapyId, int slotId,
                   Timestamp bookingDate, String status,
                   double bookedPrice) {
        this.bookingId = bookingId;
        this.clientId = clientId;
        this.therapyId = therapyId;
        this.slotId = slotId;
        this.bookingDate = bookingDate;
        this.status = status;
        this.bookedPrice = bookedPrice;
    }

    public int getBookingId() {
        return bookingId;
    }

    public int getClientId() {
        return clientId;
    }

    public int getTherapyId() {
        return therapyId;
    }

    public int getSlotId() {
        return slotId;
    }

    public Timestamp getBookingDate() {
        return bookingDate;
    }

    public String getStatus() {
        return status;
    }

    public double getBookedPrice() {
        return bookedPrice;
    }
}
