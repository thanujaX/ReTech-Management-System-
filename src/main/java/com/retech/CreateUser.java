package com.retech;

import com.retech.service.UserAuthService;

import java.io.Console;
import java.sql.SQLException;
import java.util.Arrays;

public class CreateUser {

    public static void main(String[] args) {
        Console console = System.console();

        if (console == null) {
            System.err.println(
                    "No interactive console available. Run this class from a terminal."
            );
            return;
        }

        String username = console.readLine("Username: ");
        String role = console.readLine("Role (ADMIN or USER): ");

        if (username == null || role == null) {
            System.err.println("Username and role are required.");
            return;
        }

        char[] passwordChars = console.readPassword("Password: ");

        if (passwordChars == null) {
            System.err.println("Password is required.");
            return;
        }

        try {
            String password = new String(passwordChars);

            UserAuthService service = new UserAuthService();
            service.createUser(
                    username,
                    password,
                    role.trim().toUpperCase()
            );

            System.out.println("User created successfully.");

        } catch (IllegalArgumentException exception) {
            System.err.println(exception.getMessage());

        } catch (SQLException exception) {
            System.err.println(
                    "Could not create user. Check the database and username."
            );
            exception.printStackTrace();

        } finally {
            Arrays.fill(passwordChars, '\0');
        }
    }
}