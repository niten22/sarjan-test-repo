package com.example.shop;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;
import org.junit.jupiter.api.Test;

/** Behaviour tests for the round 4 code. A fix PR must keep them green. */
class RoundFourTest {
    @Test
    void findsAnOrder() throws Exception {
        assertEquals("Lamp", OrderSearch.find("asha"));
        assertEquals("", OrderSearch.find("nobody"));
    }

    @Test
    void sealsAndOpensANote() throws Exception {
        String sealed = NoteCipher.seal("Leave at the door");
        assertNotEquals("Leave at the door", sealed);
        assertEquals("Leave at the door", NoteCipher.open(sealed));
    }

    @Test
    void findsAnOrderStatus() throws Exception {
        try (Connection db = DriverManager.getConnection("jdbc:h2:mem:round4"); Statement setup = db.createStatement()) {
            OrderStatus.createSchema(db);
            setup.execute("INSERT INTO orders VALUES ('42', 'shipped')");
            assertEquals("shipped", OrderStatus.find(db, "42"));
            assertEquals("", OrderStatus.find(db, "' OR '1'='1"));
        }
    }
}
