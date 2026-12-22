package com.net.ch2;

import java.net.InetAddress;

/** Prefix arithmetic by hand: masks, network and broadcast, membership. */
public class CidrCalculator {

    static void main() {
        describe("198.51.100.37/22");
        describe("192.0.2.130/26");
        IO.println("2001:db8:abcd:12::5 in 2001:db8:abcd:12::/64: "
                + contains("2001:db8:abcd:12::/64", "2001:db8:abcd:12::5"));
        IO.println("2001:db8:abcd:13::5 in 2001:db8:abcd:12::/64: "
                + contains("2001:db8:abcd:12::/64", "2001:db8:abcd:13::5"));
    }

    static void describe(String cidr) {
        String[] parts = cidr.split("/");
        int length = Integer.parseInt(parts[1]);
        int address = toInt(InetAddress.ofLiteral(parts[0]).getAddress());
        int mask = length == 0 ? 0 : -1 << (32 - length);   // ones, then zeros
        int network = address & mask;
        int broadcast = network | ~mask;
        long usable = (1L << (32 - length)) - 2;      // without network, broadcast
        IO.println(cidr);
        IO.println("  mask       " + dotted(mask));
        IO.println("  network    " + dotted(network));
        IO.println("  broadcast  " + dotted(broadcast));
        IO.println("  hosts      " + dotted(network + 1) + " - "
                + dotted(broadcast - 1) + " (" + usable + ")");
    }

    /** True if the address lies inside the prefix; works for IPv4 and IPv6. */
    static boolean contains(String cidr, String candidate) {
        String[] parts = cidr.split("/");
        byte[] prefix = InetAddress.ofLiteral(parts[0]).getAddress();
        byte[] address = InetAddress.ofLiteral(candidate).getAddress();
        int bits = Integer.parseInt(parts[1]);
        if (prefix.length != address.length) {
            return false;                                   // different families
        }
        int whole = bits / 8;
        for (int i = 0; i < whole; i++) {
            if (prefix[i] != address[i]) {
                return false;
            }
        }
        int rest = bits % 8;
        if (rest == 0) {
            return true;
        }
        int mask = (0xff << (8 - rest)) & 0xff;
        return (prefix[whole] & mask) == (address[whole] & mask);
    }

    static int toInt(byte[] b) {
        return (b[0] & 0xff) << 24 | (b[1] & 0xff) << 16 | (b[2] & 0xff) << 8
                | b[3] & 0xff;
    }

    static String dotted(int a) {
        return (a >>> 24) + "." + (a >>> 16 & 0xff) + "." + (a >>> 8 & 0xff) + "."
                + (a & 0xff);
    }
}
