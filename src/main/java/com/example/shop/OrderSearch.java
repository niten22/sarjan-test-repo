package com.example.shop;

import java.io.StringReader;
import javax.xml.xpath.XPath;
import javax.xml.xpath.XPathExpressionException;
import javax.xml.xpath.XPathFactory;
import org.xml.sax.InputSource;

/** Round 4: the customer name goes straight into the XPath expression (CWE-643). */
final class OrderSearch {
    private static final String ORDERS =
            "<orders><order customer='asha'>Lamp</order><order customer='ravi'>Desk</order></orders>";

    private OrderSearch() {}

    static String find(String customer) throws XPathExpressionException {
        XPath xpath = XPathFactory.newInstance().newXPath();
        return xpath.evaluate("/orders/order[@customer='" + customer + "']", new InputSource(new StringReader(ORDERS)));
    }
}
