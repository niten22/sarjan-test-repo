package com.example.shop;

import java.io.IOException;
import java.net.InetAddress;

final class NetworkTools {
    private NetworkTools() {}

    static String ping(String host) throws IOException {
        if (!host.matches("[A-Za-z0-9.-]{1,253}")) {
            throw new IllegalArgumentException("Invalid host");
        }
        return InetAddress.getByName(host).isReachable(2000) ? "up" : "down";
    }
}
