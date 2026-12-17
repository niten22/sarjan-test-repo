package com.example.shop;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.sql.Connection;
import java.sql.DriverManager;
import java.util.List;
import org.junit.jupiter.api.Test;

/** Attack tests. Removed on the vulnerable branch, where they would fail by design. */
class SecurityRegressionTest {
    @Test
    void sqlInjectionReturnsNothing() throws Exception {
        try (Connection db = DriverManager.getConnection("jdbc:h2:mem:")) {
            CustomerRepository customers = new CustomerRepository(db);
            customers.createSchema();
            assertEquals(List.of(), customers.findByName("' OR '1'='1"));
            assertEquals(List.of(), customers.findByCity("' OR '1'='1"));
        }
    }

    @Test
    void commandInjectionIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> NetworkTools.ping("localhost; id"));
    }
}
