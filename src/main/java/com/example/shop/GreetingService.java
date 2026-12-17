package com.example.shop;

import org.apache.commons.text.StringSubstitutor;

final class GreetingService {
    private GreetingService() {}

    static String greet(String name) {
        return StringSubstitutor.createInterpolator().replace("Hello " + name);
    }
}
