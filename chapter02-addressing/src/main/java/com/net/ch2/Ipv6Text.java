package com.net.ch2;

import java.net.Inet6Address;
import java.net.InetAddress;
import java.util.List;

/** Compares the text that Java prints for IPv6 with the RFC 5952 form. */
public class Ipv6Text {

    static void main() {
        List<String> inputs = List.of(
                "2001:0DB8:0000:0000:0000:0000:0000:0001",
                "2001:db8:0:0:1:0:0:1",
                "2001:db8::abcd:0:0:0:1",
                "::1",
                "::");
        IO.println("%-39s %-24s %s".formatted("input", "getHostAddress()", "RFC 5952"));
        for (String in : inputs) {
            InetAddress a = InetAddress.ofLiteral(in);
            IO.println("%-39s %-24s %s".formatted(
                    in, a.getHostAddress(), rfc5952(a.getAddress())));
        }
        InetAddress mapped = InetAddress.ofLiteral("::ffff:192.0.2.1");
        IO.println("::ffff:192.0.2.1 becomes "
                + mapped.getClass().getSimpleName() + " " + mapped.getHostAddress());
        Inet6Address scoped = (Inet6Address) InetAddress.ofLiteral("fe80::1%lo0");
        IO.println("fe80::1%lo0 has scope id " + scoped.getScopeId()
                + " on interface " + scoped.getScopedInterface().getName());
    }

    /** Lower case, no leading zeros, longest run of two or more zero groups as ::. */
    static String rfc5952(byte[] b) {
        int[] g = new int[8];
        for (int i = 0; i < 8; i++) {
            g[i] = (b[2 * i] & 0xff) << 8 | b[2 * i + 1] & 0xff;
        }
        int bestStart = -1, bestLen = 1;                     // a single 0 stays as 0
        for (int i = 0; i < 8; ) {
            int j = i;
            while (j < 8 && g[j] == 0) {
                j++;
            }
            if (j - i > bestLen) {                           // the first longest run
                bestStart = i;
                bestLen = j - i;
            }
            i = j == i ? i + 1 : j;
        }
        StringBuilder s = new StringBuilder();
        for (int i = 0; i < 8; i++) {
            if (i == bestStart) {
                s.append(i == 0 ? "::" : ":");
                i += bestLen - 1;
                continue;
            }
            s.append(Integer.toHexString(g[i]));
            if (i < 7) {
                s.append(':');
            }
        }
        return s.toString();
    }
}
