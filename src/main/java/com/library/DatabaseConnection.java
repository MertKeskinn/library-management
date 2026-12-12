package com.library;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {

    private static final String URL =
            "jdbc:postgresql://localhost:5432/librarymanagement";

    private static final String USER = "postgres";

    public static Connection getConnection() throws SQLException {
        String password = System.getenv("LIBRARY_DB_PASSWORD");

        if (password == null || password.isBlank()) {
            throw new SQLException("Veritabanı parolası bulunamadı!");
        }

        return DriverManager.getConnection(URL, USER, password);
    }
}