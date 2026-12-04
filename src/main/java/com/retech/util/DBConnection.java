package com.retech.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {

    private static final String
            URL = System.getenv().getOrDefault(
            "RETECH_DB_URL", "jdbc:mysql://localhost:3306/retech_db");

    private static final String
            USER = System.getenv().getOrDefault("RETECH_DB_USER", "root");

    private static final String
            PASSWORD = System.getenv().getOrDefault("RETECH_DB_PASSWORD", "1234");

    public static Connection getConnection() throws SQLException {

        return DriverManager.getConnection(
                URL,
                USER,
                PASSWORD
        );
    }


    public static void main(String[] args) {

        try (Connection connection = getConnection()) {

            if (connection != null) {
                System.out.println("Database Connected Successfully!");
            }

        } catch (SQLException e) {

            System.out.println("Database Connection Failed!");
            System.out.println(e.getMessage());
        }
    }
}
