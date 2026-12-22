package com.net.ch2;

import java.net.InetAddress;
import java.util.List;

/** What the predicates of InetAddress say about special addresses. */
public class AddressKinds {

    static void main() {
        List<String> inputs = List.of(
                "127.0.0.1", "::1", "0.0.0.0", "::", "169.254.10.1",
                "fe80::1", "10.1.2.3", "172.16.5.4", "192.168.1.9", "100.64.0.1",
                "fd12:3456::1", "fec0::1", "224.0.0.251", "203.0.113.5", "2001:db8::1");
        IO.println("address          loop  any  link  site  mcast");
        for (String in : inputs) {
            InetAddress a = InetAddress.ofLiteral(in);
            IO.println("%-16s %-5s %-4s %-5s %-5s %s".formatted(in,
                    mark(a.isLoopbackAddress()), mark(a.isAnyLocalAddress()),
                    mark(a.isLinkLocalAddress()), mark(a.isSiteLocalAddress()),
                    mark(a.isMulticastAddress())));
        }
    }

    static String mark(boolean b) {
        return b ? "yes" : "-";
    }
}
