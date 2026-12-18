package com.example.shop;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/** Round 2: hard-coded database password (CWE-798). The value is a random fake. */
final class ReportDatabase {
    static final String URL = "jdbc:mysql://reports.internal.example:3306/reports";
    static final String USER = "report_writer";
    static final String PASSWORD = System.getenv("PASSWORD");

    private ReportDatabase() {}

    static Connection connect() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
