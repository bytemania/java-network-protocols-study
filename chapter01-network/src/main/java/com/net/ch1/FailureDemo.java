package com.net.ch1;

import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.Socket;

/** Reproduces three ways in which a first connection can fail. */
public class FailureDemo {

    public static void main(String[] args) throws Exception {
        InetAddress loopback = InetAddress.getLoopbackAddress();

        // 1. Nobody listens: find a free port, release it, then connect to it
        int freePort;
        try (ServerSocket probe = new ServerSocket(0, 1, loopback)) {
            freePort = probe.getLocalPort();
        }
        attempt("refused", () -> {
            try (Socket s = new Socket()) {
                s.connect(new InetSocketAddress(loopback, freePort), 2_000);
            }
        });

        // 2. No answer at all: 192.0.2.1 is TEST-NET-1 (RFC 5737), never routed
        attempt("connect timeout", () -> {
            try (Socket s = new Socket()) {
                s.connect(new InetSocketAddress("192.0.2.1", 7), 1_000);
            }
        });

        // 3. Connected, but the server never writes
        try (ServerSocket silent = new ServerSocket(0, 1, loopback)) {
            attempt("read timeout", () -> {
                try (Socket s = new Socket()) {
                    s.connect(silent.getLocalSocketAddress(), 2_000);
                    s.setSoTimeout(500);
                    s.getInputStream().read();
                }
            });
        }
    }

    interface NetworkCall {
        void run() throws IOException;
    }

    private static void attempt(String label, NetworkCall call) {
        long start = System.nanoTime();
        try {
            call.run();
            System.out.println(label + ": no exception");
        } catch (IOException e) {
            long ms = (System.nanoTime() - start) / 1_000_000;
            System.out.printf("%-16s %s: %s (%s ms)%n", label + ":",
                    e.getClass().getSimpleName(), e.getMessage(),
                    ms < 100 ? "<100" : String.valueOf(ms / 100 * 100));
        }
    }
}
