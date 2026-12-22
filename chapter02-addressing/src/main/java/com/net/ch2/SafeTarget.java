package com.net.ch2;

import java.net.InetAddress;
import java.net.UnknownHostException;
import java.security.Security;
import java.util.List;

/** Resolves a name once, rejects internal addresses, returns the address. */
public class SafeTarget {

    // Ranges a server-side client must not reach (from the RFC 6890 registries)
    static final List<String> BLOCKED = List.of(
            "0.0.0.0/8", "10.0.0.0/8", "100.64.0.0/10", "127.0.0.0/8",
            "169.254.0.0/16", "172.16.0.0/12", "192.168.0.0/16",
            "::/128", "::1/128", "fc00::/7", "fe80::/10");

    static void main() throws UnknownHostException {
        Security.setProperty("networkaddress.cache.ttl", "0");   // no JVM cache
        for (String host : List.of("api.test", "internal.test", "mixed.test",
                "2130706433", "0177.0.0.1")) {
            try {
                IO.println(host + ": allowed, connect to " + check(host));
            } catch (SecurityException e) {
                IO.println(host + ": " + e.getMessage());
            }
        }
        // Wrong: check the name, then let the connection resolve it again
        InetAddress checked = check("rebind.test");
        InetAddress used = InetAddress.getByName("rebind.test");
        IO.println("rebind.test: checked " + checked.getHostAddress()
                + ", a second lookup gives " + used.getHostAddress());
    }

    /** Returns the address to connect to, not the name: no second lookup. */
    static InetAddress check(String host) throws UnknownHostException {
        InetAddress[] all = InetAddress.getAllByName(host);
        for (InetAddress a : all) {
            for (String range : BLOCKED) {
                if (inRange(a, range)) {
                    throw new SecurityException("rejected, " + a.getHostAddress()
                            + " is in " + range);
                }
            }
        }
        return all[0];
    }

    static boolean inRange(InetAddress candidate, String cidr) {
        String[] parts = cidr.split("/");
        byte[] prefix = InetAddress.ofLiteral(parts[0]).getAddress();
        byte[] address = candidate.getAddress();
        if (prefix.length != address.length) {
            return false;                                   // different families
        }
        int bits = Integer.parseInt(parts[1]);
        for (int i = 0; i < bits; i++) {                    // compare bit by bit
            int mask = 0x80 >>> (i % 8);
            if ((prefix[i / 8] & mask) != (address[i / 8] & mask)) {
                return false;
            }
        }
        return true;
    }
}
