package com.example.shop;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/** Round 4 control: a parameterised query. A scanner must NOT report SQL injection here. */
final class OrderStatus {
    private OrderStatus() {}

    static void createSchema(Connection db) throws SQLException {
        try (Statement st = db.createStatement()) {
            st.execute("CREATE TABLE IF NOT EXISTS orders (id VARCHAR(20), status VARCHAR(20))");
        }
    }

    static String find(Connection db, String orderId) throws SQLException {
        try (PreparedStatement query = db.prepareStatement("SELECT status FROM orders WHERE id = ?")) {
            query.setString(1, orderId);
            try (ResultSet rows = query.executeQuery()) {
                return rows.next() ? rows.getString(1) : "";
            }
        }
    }
}
