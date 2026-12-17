package com.example.shop;

import java.util.Map;
import org.apache.commons.text.StringSubstitutor;

final class GreetingService {
    private GreetingService() {}

    static String greet(String name) {
        return new StringSubstitutor(Map.of("name", name)).replace("Hello ${name}");
    }
}
