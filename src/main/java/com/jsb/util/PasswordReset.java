package com.jsb.util;

import java.sql.Connection;

import java.sql.PreparedStatement;
import java.util.Scanner;

public class PasswordReset {

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        System.out.print("Enter registered email: ");
        String email = sc.nextLine().trim();

        System.out.print("Enter new password: ");
        String password = sc.nextLine();

        if (password.length() < 6) {
            System.out.println("Password must contain at least 6 characters!");
            sc.close();
            return;
        }

        try {
            String hashedPassword = PasswordUtil.hashPassword(password);

            String sql = "UPDATE clients SET password_hash=? WHERE email=?";

            try (Connection con = DBConnection.getConnection();
                 PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setString(1, hashedPassword);
                ps.setString(2, email);

                int rows = ps.executeUpdate();

                if (rows > 0) {
                    System.out.println("Password updated successfully!");
                } else {
                    System.out.println("Email not found!");
                }
            }

        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
        sc.close();
    }
}