package com.net.ch2;

import java.net.Inet4Address;
import java.net.InetAddress;
import java.util.List;

/** The same text read by the Java parser and by the POSIX (C library) parser. */
public class LiteralParsing {

    static void main() {
        List<String> inputs = List.of(
                "127.0.0.1", "127.1", "2130706433", "1.2.3",
                "0177.0.0.1", "0x7f.0.0.1", "::ffff:127.0.0.1");
        IO.println("%-18s %-16s %s".formatted("text", "ofLiteral", "ofPosixLiteral"));
        for (String in : inputs) {
            IO.println("%-18s %-16s %s".formatted(in, java(in), posix(in)));
        }
    }

    static String java(String text) {
        try {
            return InetAddress.ofLiteral(text).getHostAddress();
        } catch (IllegalArgumentException e) {
            return "rejected";
        }
    }

    static String posix(String text) {
        try {
            return Inet4Address.ofPosixLiteral(text).getHostAddress();
        } catch (IllegalArgumentException e) {
            return "rejected";
        }
    }
}
