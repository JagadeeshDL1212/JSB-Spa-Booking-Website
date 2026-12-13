
package com.jsb.model;

public class Therapist {

    private int therapistId;
    private String name;
    private String specialization;
    private String phone;
    private String email;
    private boolean active;

    public Therapist(int therapistId, String name,
                     String specialization, String phone,
                     String email, boolean active) {
        this.therapistId = therapistId;
        this.name = name;
        this.specialization = specialization;
        this.phone = phone;
        this.email = email;
        this.active = active;
    }

    public int getTherapistId() {
        return therapistId;
    }

    public String getName() {
        return name;
    }

    public String getSpecialization() {
        return specialization;
    }

    public String getPhone() {
        return phone;
    }

    public String getEmail() {
        return email;
    }

    public boolean isActive() {
        return active;
    }
}
