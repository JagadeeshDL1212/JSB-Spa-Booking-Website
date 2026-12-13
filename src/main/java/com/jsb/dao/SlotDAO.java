
package com.jsb.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Time;
import java.time.LocalDate;
import java.time.DayOfWeek;
import java.util.ArrayList;

import com.jsb.model.Slot;
import com.jsb.util.DBConnection;

public class SlotDAO {

    // Get slots for a particular therapy
    public ArrayList<Slot> getAvailableSlots(
            LocalDate date, int therapyId) {

        ArrayList<Slot> list = new ArrayList<>();

        String sql = "SELECT * FROM slots "
                + "WHERE slot_date = ? "
                + "AND therapy_id = ? "
                + "AND status = 'AVAILABLE' "
                + "AND (slot_date > CURDATE() "
                + "OR (slot_date = CURDATE() "
                + "AND start_time > CURTIME())) "
                + "ORDER BY start_time";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setDate(1, java.sql.Date.valueOf(date));
            ps.setInt(2, therapyId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    Slot slot = new Slot(
                        rs.getInt("slot_id"),
                        rs.getInt("therapist_id"),
                        rs.getDate("slot_date").toLocalDate(),
                        rs.getTime("start_time").toLocalTime(),
                        rs.getTime("end_time").toLocalTime(),
                        rs.getString("status")
                    );

                    list.add(slot);
                }
            }

        } catch (Exception e) {
            System.out.println("Slot Error: " + e.getMessage());
        }

        return list;
    }

    // Keep the original method for compatibility
    public ArrayList<Slot> getAvailableSlots(LocalDate date) {

        ArrayList<Slot> list = new ArrayList<>();

        String sql = "SELECT * FROM slots "
                + "WHERE slot_date = ? "
                + "AND status = 'AVAILABLE' "
                + "AND (slot_date > CURDATE() "
                + "OR (slot_date = CURDATE() "
                + "AND start_time > CURTIME())) "
                + "ORDER BY start_time";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setDate(1, java.sql.Date.valueOf(date));

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    Slot slot = new Slot(
                        rs.getInt("slot_id"),
                        rs.getInt("therapist_id"),
                        rs.getDate("slot_date").toLocalDate(),
                        rs.getTime("start_time").toLocalTime(),
                        rs.getTime("end_time").toLocalTime(),
                        rs.getString("status")
                    );

                    list.add(slot);
                }
            }

        } catch (Exception e) {
            System.out.println("Slot Error: " + e.getMessage());
        }

        return list;
    }

    // Generate two sessions for each therapy
    public void generateSlotsForDate(LocalDate date) {

        if (date.getDayOfWeek() == DayOfWeek.SUNDAY) {
            return;
        }

        int[] therapyIds = {1, 2, 3, 4, 5};

        int[] therapistIds = {1, 2, 3, 4, 5};

        String[][] startTimes = {
            {"09:00:00", "10:00:00"},
            {"11:00:00", "12:00:00"},
            {"14:00:00", "15:00:00"},
            {"16:00:00", "17:00:00"},
            {"16:00:00", "17:00:00"}
        };

        String checkCountSql =
                "SELECT COUNT(*) FROM slots "
                + "WHERE slot_date = ? AND therapy_id = ?";

        String checkTimeSql =
                "SELECT COUNT(*) FROM slots "
                + "WHERE slot_date = ? AND therapist_id = ? "
                + "AND start_time = ?";

        String insertSql =
                "INSERT INTO slots "
                + "(therapy_id, therapist_id, slot_date, "
                + "start_time, end_time, status) "
                + "VALUES (?, ?, ?, ?, ?, 'AVAILABLE')";

        try (Connection con = DBConnection.getConnection()) {

            for (int i = 0; i < therapyIds.length; i++) {

                int existingCount = 0;

                try (PreparedStatement check =
                        con.prepareStatement(checkCountSql)) {

                    check.setDate(1, java.sql.Date.valueOf(date));
                    check.setInt(2, therapyIds[i]);

                    try (ResultSet rs = check.executeQuery()) {
                        if (rs.next()) {
                            existingCount = rs.getInt(1);
                        }
                    }
                }

                for (int j = 0;
                     j < 2 && existingCount < 2;
                     j++) {

                    Time start = Time.valueOf(startTimes[i][j]);

                    boolean slotExists = false;

                    try (PreparedStatement check =
                            con.prepareStatement(checkTimeSql)) {

                        check.setDate(1, java.sql.Date.valueOf(date));
                        check.setInt(2, therapistIds[i]);
                        check.setTime(3, start);

                        try (ResultSet rs = check.executeQuery()) {
                            if (rs.next() && rs.getInt(1) > 0) {
                                slotExists = true;
                            }
                        }
                    }

                    if (!slotExists) {

                        try (PreparedStatement insert =
                                con.prepareStatement(insertSql)) {

                            insert.setInt(1, therapyIds[i]);
                            insert.setInt(2, therapistIds[i]);
                            insert.setDate(3,
                                    java.sql.Date.valueOf(date));
                            insert.setTime(4, start);
                            insert.setTime(5,
                                    Time.valueOf(
                                        startTimes[i][j]
                                    ));

                            // End time is one hour after start
                            insert.setTime(5, Time.valueOf(
                                start.toLocalTime().plusHours(1)
                            ));

                            insert.executeUpdate();
                            existingCount++;
                        }
                    }
                }
            }

            System.out.println(
                "Therapy-wise slots generated successfully!"
            );

        } catch (Exception e) {
            System.out.println(
                "Slot generation error: " + e.getMessage()
            );
        }
    }
}
