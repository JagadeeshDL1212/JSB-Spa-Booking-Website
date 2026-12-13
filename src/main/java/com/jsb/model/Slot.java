
package com.jsb.model;

import java.time.LocalDate;
import java.time.LocalTime;

public class Slot {

    private int slotId;
    private int therapistId;
    private LocalDate slotDate;
    private LocalTime startTime;
    private LocalTime endTime;
    private String status;

    public Slot(int slotId, int therapistId,
                LocalDate slotDate, LocalTime startTime,
                LocalTime endTime, String status) {
        this.slotId = slotId;
        this.therapistId = therapistId;
        this.slotDate = slotDate;
        this.startTime = startTime;
        this.endTime = endTime;
        this.status = status;
    }

    public int getSlotId() {
        return slotId;
    }

    public int getTherapistId() {
        return therapistId;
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
}
