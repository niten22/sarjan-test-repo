package com.example.shop;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/** Behaviour tests for the round 3 code. A fix PR must keep them green. */
class RoundThreeTest {
    @Test
    void sealsAndOpensACard() throws Exception {
        String sealed = CardVault.seal("4111111111111111");
        assertNotEquals("4111111111111111", sealed);
        assertEquals("4111111111111111", CardVault.open(sealed));
    }

    @Test
    void loadsAPlugin() throws Exception {
        assertEquals("StringBuilder", PluginLoader.load("java.lang.StringBuilder"));
    }

    @Test
    void signsAReceipt() throws Exception {
        String signed = DocumentSigner.sign("order 42: 250 INR");
        assertTrue(DocumentSigner.verify("order 42: 250 INR", signed));
        assertEquals(false, DocumentSigner.verify("order 42: 999 INR", signed));
    }
}
