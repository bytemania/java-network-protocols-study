package com.net.ch2;

import java.net.InetAddress;
import java.net.InterfaceAddress;
import java.net.NetworkInterface;
import java.net.SocketException;

/** Lists the interfaces that are up, with the kind and prefix of each address. */
public class Interfaces {

    static void main() throws SocketException {
        for (NetworkInterface ni : NetworkInterface.networkInterfaces().toList()) {
            if (!ni.isUp() || ni.getInterfaceAddresses().isEmpty()) {
                continue;
            }
            IO.println("%-6s index %-2d mtu %-5d%s".formatted(ni.getName(),
                    ni.getIndex(), ni.getMTU(), ni.isLoopback() ? " loopback" : ""));
            for (InterfaceAddress ia : ni.getInterfaceAddresses()) {
                InetAddress a = ia.getAddress();
                // Print only the kind and prefix: real addresses identify the machine
                String text = a.isLoopbackAddress() ? a.getHostAddress() : kind(a);
                IO.println("       %-22s /%d".formatted(text,
                        ia.getNetworkPrefixLength()));
            }
        }
    }

    static String kind(InetAddress a) {
        String family = a.getAddress().length == 4 ? "IPv4" : "IPv6";
        if (a.isLinkLocalAddress()) {
            return family + " link-local";
        }
        if (a.isSiteLocalAddress()) {
            return family + " private";
        }
        if ((a.getAddress()[0] & 0xfe) == 0xfc && family.equals("IPv6")) {
            return "IPv6 unique local";
        }
        return family + " global";
    }
}
