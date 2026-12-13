
package com.jsb.model;

public class Therapy {

    private int therapyId;
    private String therapyName;
    private String description;
    private int durationMinutes;
    private double price;
    private boolean active;

    public Therapy(int therapyId, String therapyName,
                   String description, int durationMinutes,
                   double price, boolean active) {

        this.therapyId = therapyId;
        this.therapyName = therapyName;
        this.description = description;
        this.durationMinutes = durationMinutes;
        this.price = price;
        this.active = active;
    }

    public int getTherapyId() {
        return therapyId;
    }

    public String getTherapyName() {
        return therapyName;
    }

    public String getDescription() {
        return description;
    }

    public int getDurationMinutes() {
        return durationMinutes;
    }

    public double getPrice() {
        return price;
    }

    public boolean isActive() {
        return active;
    }
}
