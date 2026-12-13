package com.jsb.model;

import java.time.LocalDate;
import java.time.LocalTime;

public class BookingHistory {

    private int bookingId;
    private String therapyName;
    private String therapistName;
    private LocalDate slotDate;
    private LocalTime startTime;
    private LocalTime endTime;
    private String status;
    private double price;

    public BookingHistory(int bookingId, String therapyName,
            String therapistName, LocalDate slotDate,
            LocalTime startTime, LocalTime endTime,
            String status, double price) {

        this.bookingId = bookingId;
        this.therapyName = therapyName;
        this.therapistName = therapistName;
        this.slotDate = slotDate;
        this.startTime = startTime;
        this.endTime = endTime;
        this.status = status;
        this.price = price;
    }

    public int getBookingId() {
        return bookingId;
    }

    public String getTherapyName() {
        return therapyName;
    }

    public String getTherapistName() {
        return therapistName;
    }

    public LocalDate getSlotDate() {
        return slotDate;
    }

    public LocalTime getStartTime() {
        return startTime;
    }

    public LocalTime getEndTime() {
        return endTime;
    }

    public String getStatus() {
        return status;
    }

    public double getPrice() {
        return price;
    }
}
