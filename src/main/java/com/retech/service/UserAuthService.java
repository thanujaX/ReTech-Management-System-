package com.retech.service;

import com.retech.util.DBConnection;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class UserAuthService {

    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    public void createUser(String username, String password, String role)
            throws SQLException {

        String cleanUsername = username == null ? "" : username.trim();

        if (cleanUsername.isEmpty() || cleanUsername.length() > 100) {
            throw new IllegalArgumentException("Enter a valid username.");
        }

        if (password == null || !password.matches("[0-9]{4}")) {
            throw new IllegalArgumentException(
                    "Password must contain exactly 4 digits."
            );
        }

        if (!"ADMIN".equals(role) && !"USER".equals(role)) {
            throw new IllegalArgumentException("Invalid user role.");
        }

        String passwordHash = encoder.encode(password);

        String sql = """
                INSERT INTO users (username, password_hash, role, active)
                VALUES (?, ?, ?, TRUE)
                """;

        try (
                Connection connection = DBConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)
        ) {
            statement.setString(1, cleanUsername);
            statement.setString(2, passwordHash);
            statement.setString(3, role);

            statement.executeUpdate();
        }
    }

    public boolean authenticate(String username, String password)
            throws SQLException {

        String sql = """
                SELECT password_hash
                FROM users
                WHERE username = ? AND active = TRUE
                """;

        try (
                Connection connection = DBConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)
        ) {
            statement.setString(1, username);

            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) {
                    return false;
                }

                String passwordHash = result.getString("password_hash");
                return encoder.matches(password, passwordHash);
            }
        }
    }
}