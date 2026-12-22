package com.net.ch2;

import java.io.IOException;
import java.net.InetAddress;
import java.net.ServerSocket;

/** Shows the ports that the system picks, and whether a low port can be bound. */
public class EphemeralPorts {

    static void main() throws IOException {
        InetAddress loopback = InetAddress.getLoopbackAddress();
        StringBuilder ports = new StringBuilder("port 0 gave:");
        for (int i = 0; i < 5; i++) {
            try (ServerSocket s = new ServerSocket(0, 1, loopback)) {
                ports.append(' ').append(s.getLocalPort());
            }
        }
        IO.println(ports);
        for (InetAddress a : new InetAddress[] {loopback, null}) {  // null: wildcard
            String where = a == null ? "wildcard" : a.getHostAddress();
            try (ServerSocket low = new ServerSocket(80, 1, a)) {
                IO.println("port " + low.getLocalPort() + " on " + where + ": bound");
            } catch (IOException e) {
                IO.println("port 80 on " + where + ": " + e.getMessage());
            }
        }
    }
}
