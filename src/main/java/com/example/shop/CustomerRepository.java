package com.example.shop;

import java.sql.Connection;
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
        try (java.sql.PreparedStatement st = prepare(db, "SELECT name FROM customer WHERE name = ?", name)) {
            return names(st.executeQuery());
        }
    }

    List<String> findByCity(String city) throws SQLException {
        try (java.sql.PreparedStatement st = prepare(db, "SELECT name FROM customer WHERE city = ?", city)) {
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

    private static java.sql.PreparedStatement prepare(java.sql.Connection connection, String sql, Object... values)
            throws java.sql.SQLException {
        java.sql.PreparedStatement statement = connection.prepareStatement(sql);
        for (int i = 0; i < values.length; i++) {
            statement.setObject(i + 1, values[i]);
        }
        return statement;
    }
}
