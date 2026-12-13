package com.jsb.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;

import com.jsb.model.Therapist;
import com.jsb.util.DBConnection;

public class TherapistDAO {

    public ArrayList<Therapist> getAllTherapists() {

        ArrayList<Therapist> list = new ArrayList<>();

        String sql = "SELECT * FROM therapists WHERE is_active = 1";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                Therapist therapist = new Therapist(
                    rs.getInt("therapist_id"),
                    rs.getString("name"),
                    rs.getString("specialization"),
                    rs.getString("phone"),
                    rs.getString("email"),
                    rs.getBoolean("is_active")
                );

                list.add(therapist);
            }

        } catch (Exception e) {
            System.out.println("Therapist Error: " + e.getMessage());
        }

        return list;
    }
    public double getTherapyPrice(int therapyId) {

        String sql = "SELECT price FROM therapies "
                   + "WHERE therapy_id = ? AND is_active = 1";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, therapyId);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return rs.getDouble("price");
                }
            }

        } catch (Exception e) {
            System.out.println("Price Error: " + e.getMessage());
        }

        return -1;
    }
}