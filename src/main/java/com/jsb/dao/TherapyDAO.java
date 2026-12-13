

package com.jsb.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;

import com.jsb.model.Therapy;
import com.jsb.util.DBConnection;

public class TherapyDAO {

    public ArrayList<Therapy> getAllTherapies() {

        ArrayList<Therapy> list = new ArrayList<>();

        String sql = "SELECT * FROM therapies WHERE is_active = 1";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                Therapy therapy = new Therapy(
                    rs.getInt("therapy_id"),
                    rs.getString("therapy_name"),
                    rs.getString("description"),
                    rs.getInt("duration_minutes"),
                    rs.getDouble("price"),
                    rs.getBoolean("is_active")
                );

                list.add(therapy);
            }

        } catch (Exception e) {
            System.out.println("Therapy Error: " + e.getMessage());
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
