package com.net.ch2;

import java.net.InetAddress;
import java.net.UnknownHostException;
import java.security.Security;
import java.util.Arrays;

/** Counts how often the JVM asks the resolver, for a given cache TTL. */
public class ResolverCache {

    static void main(String[] args) throws Exception {
        String ttl = args.length > 0 ? args[0] : "30";
        // Must be set before the first lookup; the JVM reads it only once
        Security.setProperty("networkaddress.cache.ttl", ttl);
        IO.println("networkaddress.cache.ttl=" + ttl);

        for (int i = 0; i < 3; i++) {
            InetAddress[] all = InetAddress.getAllByName("echo.test");
            IO.println("echo.test -> " + Arrays.toString(all));
        }
        for (int i = 0; i < 3; i++) {
            try {
                InetAddress.getByName("missing.test");
            } catch (UnknownHostException e) {
                IO.println("missing.test -> " + e.getMessage());
            }
        }
        IO.println("resolver calls: " + TestNamesProvider.LOOKUPS.get());
    }
}
