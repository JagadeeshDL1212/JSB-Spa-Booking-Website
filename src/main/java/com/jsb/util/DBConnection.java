package com.jsb.util;

import java.io.FileInputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.util.Properties;

/**
 * Database connection used by all DAO classes.
 *
 * The connection details are NOT written in the code. They are read from:
 *   1. environment variables  DB_URL, DB_USER, DB_PASSWORD   (used on the hosting server), or
 *   2. a local file db.local.properties in the project folder (used on your own computer).
 * If neither is present, a local MySQL with user "root" and an empty password is assumed.
 */
public class DBConnection {

    private static final String URL;
    private static final String USER;
    private static final String PASSWORD;

    static {
        Properties local = new Properties();
        try (FileInputStream in = new FileInputStream("db.local.properties")) {
            local.load(in);
        } catch (Exception e) {
            // the local file is optional
        }

        URL = pick("DB_URL", local, "url",
                   "jdbc:mysql://localhost:3306/spa_wellness_db");
        USER = pick("DB_USER", local, "user", "root");
        PASSWORD = pick("DB_PASSWORD", local, "password", "");
    }

    private static String pick(String envName, Properties local,
                               String key, String defaultValue) {

        String value = System.getenv(envName);

        if (value == null || value.isBlank()) {
            value = local.getProperty(key);
        }
        return (value == null || value.isBlank()) ? defaultValue : value.trim();
    }

    public static Connection getConnection() {

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            return DriverManager.getConnection(URL, USER, PASSWORD);

        } catch (Exception e) {
            System.out.println("Database Connection Failed!");
            e.printStackTrace();
            return null;
        }
    }
}
