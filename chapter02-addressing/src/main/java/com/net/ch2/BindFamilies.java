package com.net.ch2;

import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.List;

/** Which clients reach a server bound to the wildcard or to the IPv4 loopback. */
public class BindFamilies {

    static void main() throws IOException {
        IO.println("preferIPv4Stack=" + System.getProperty(
                "java.net.preferIPv4Stack", "false"));
        try (ServerSocket any = new ServerSocket(0)) {        // wildcard address
            report("wildcard", any);
        }
        try (ServerSocket v4 = new ServerSocket(0, 50,
                InetAddress.ofLiteral("127.0.0.1"))) {
            report("127.0.0.1", v4);
        }
    }

    static void report(String label, ServerSocket server) {
        IO.println("server bound to " + label + ": "
                + server.getLocalSocketAddress());
        for (String client : List.of("127.0.0.1", "::1")) {
            try (Socket s = new Socket()) {
                s.connect(new InetSocketAddress(InetAddress.ofLiteral(client),
                        server.getLocalPort()), 1_000);
                IO.println("  from " + client + ": connected");
            } catch (IOException e) {
                IO.println("  from " + client + ": " + e.getMessage());
            }
        }
    }
}
