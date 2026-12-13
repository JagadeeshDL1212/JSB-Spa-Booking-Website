
package com.jsb.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import com.jsb.util.PasswordUtil;

import com.jsb.model.Client;
import com.jsb.util.DBConnection;

public class ClientDAO {

	public boolean registerClient(Client client) {

	    String checkSql =
	        "SELECT client_id FROM clients WHERE email = ?";

	    String insertSql =
	        "INSERT INTO clients "
	        + "(name, phone, email, password_hash, gender) "
	        + "VALUES (?, ?, ?, ?, ?)";

	    try (Connection con = DBConnection.getConnection()) {

	        try (PreparedStatement check =
	             con.prepareStatement(checkSql)) {

	            check.setString(1, client.getEmail());

	            try (ResultSet rs = check.executeQuery()) {
	                if (rs.next()) {
	                    System.out.println("Email already registered!");
	                    return false;
	                }
	            }
	        }

	        try (PreparedStatement ps =
	             con.prepareStatement(insertSql)) {

	            String hashedPassword =
	                PasswordUtil.hashPassword(client.getPassword());

	            ps.setString(1, client.getName());
	            ps.setString(2, client.getPhone());
	            ps.setString(3, client.getEmail());
	            ps.setString(4, hashedPassword);
	            ps.setString(5, client.getGender());

	            return ps.executeUpdate() > 0;
	        }

	    } catch (Exception e) {
	        System.out.println("Registration Error: " + e.getMessage());
	        return false;
	    }
	}
	public Client loginClient(String email, String password) {

	    String sql = "SELECT * FROM clients WHERE email = ?";

	    try (Connection con = DBConnection.getConnection();
	         PreparedStatement ps = con.prepareStatement(sql)) {

	        ps.setString(1, email);

	        try (ResultSet rs = ps.executeQuery()) {

	            if (rs.next()) {

	                String storedHash = rs.getString("password_hash");

	                if (PasswordUtil.verifyPassword(password, storedHash)) {

	                    Client client = new Client(
	                        rs.getString("name"),
	                        rs.getString("phone"),
	                        rs.getString("email"),
	                        storedHash,
	                        rs.getString("gender")
	                    );

	                    client.setClientId(rs.getInt("client_id"));
	                    return client;
	                }
	            }
	        }

	    } catch (Exception e) {
	        System.out.println("Login Error: " + e.getMessage());
	    }

	    return null;
	}public boolean emailExists(String email) {

    String sql = "SELECT client_id FROM clients WHERE email = ?";

    try (Connection con = DBConnection.getConnection();
         PreparedStatement ps = con.prepareStatement(sql)) {

        ps.setString(1, email);

        try (ResultSet rs = ps.executeQuery()) {
            return rs.next();
        }

    } catch (Exception e) {
        System.out.println("Email Check Error: " + e.getMessage());
        return false;
    }
}
}
