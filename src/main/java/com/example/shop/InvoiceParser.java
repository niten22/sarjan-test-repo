package com.example.shop;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import javax.xml.parsers.DocumentBuilderFactory;
import org.w3c.dom.Document;
import org.w3c.dom.NodeList;

/** Round 2: XML external entities (CWE-611). */
final class InvoiceParser {
    private InvoiceParser() {}

    static double total(String xml) throws Exception {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        Document doc = factory.newDocumentBuilder()
                .parse(new ByteArrayInputStream(xml.getBytes(StandardCharsets.UTF_8)));
        NodeList amounts = doc.getElementsByTagName("amount");
        double total = 0;
        for (int i = 0; i < amounts.getLength(); i++) {
            total += Double.parseDouble(amounts.item(i).getTextContent().trim());
        }
        return total;
    }
}
