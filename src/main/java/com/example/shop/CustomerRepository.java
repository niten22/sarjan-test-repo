package com.example.shop;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

final class CustomerRepository {
    private final Connection db;

    CustomerRepository(Connection db) {
        this.db = db;
    }

    void createSchema() throws SQLException {
        try (Statement st = db.createStatement()) {
            st.execute("CREATE TABLE IF NOT EXISTS customer (name VARCHAR(100), city VARCHAR(100))");
            st.execute("INSERT INTO customer VALUES ('Asha', 'Ahmedabad'), ('Ravi', 'Surat')");
        }
    }

    List<String> findByName(String name) throws SQLException {
        try (PreparedStatement st = db.prepareStatement("SELECT name FROM customer WHERE name = ?")) {
            st.setString(1, name);
            return names(st.executeQuery());
        }
    }

    List<String> findByCity(String city) throws SQLException {
        try (PreparedStatement st = db.prepareStatement("SELECT name FROM customer WHERE city = ?")) {
            st.setString(1, city);
            return names(st.executeQuery());
        }
    }

    private static List<String> names(ResultSet rows) throws SQLException {
        List<String> result = new ArrayList<>();
        while (rows.next()) {
            result.add(rows.getString("name"));
        }
        return result;
    }
}
