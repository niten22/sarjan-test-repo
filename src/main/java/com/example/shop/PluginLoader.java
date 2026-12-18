package com.example.shop;

/** Round 3: any class named in the request is loaded and created (CWE-470). */
final class PluginLoader {
    private PluginLoader() {}

    static String load(String className) throws Exception {
        Object plugin = Class.forName(className).getDeclaredConstructor().newInstance();
        return plugin.getClass().getSimpleName();
    }
}
