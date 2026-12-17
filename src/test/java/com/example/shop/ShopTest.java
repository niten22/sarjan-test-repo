package com.example.shop;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.util.List;
import org.apache.logging.log4j.LogManager;
import org.junit.jupiter.api.Test;

/** Behaviour tests. They pass on every branch, so a fix PR must keep them green. */
class ShopTest {
    @Test
    void findsCustomers() throws Exception {
        try (Connection db = DriverManager.getConnection("jdbc:h2:mem:")) {
            CustomerRepository customers = new CustomerRepository(db);
            customers.createSchema();
            assertEquals(List.of("Asha"), customers.findByName("Asha"));
            assertEquals(List.of("Ravi"), customers.findByCity("Surat"));
        }
    }

    @Test
    void greets() {
        assertEquals("Hello Asha", GreetingService.greet("Asha"));
    }

    @Test
    void loadsConfig() {
        byte[] yaml = "name: shop\nport: 9090\n".getBytes(StandardCharsets.UTF_8);
        AppConfig config = ConfigLoader.load(new ByteArrayInputStream(yaml));
        assertEquals("shop", config.getName());
        assertEquals(9090, config.getPort());
    }

    @Test
    void logs() {
        LogManager.getLogger(ShopTest.class).info("log4j works: {}", "yes");
    }
}
