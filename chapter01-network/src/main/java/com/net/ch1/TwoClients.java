package com.net.ch1;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

/** Client A stays connected and idle; client B measures how long it waits. */
public class TwoClients {

    public static void main(String[] args) throws Exception {
        int port = Integer.parseInt(args[0]);
        InetSocketAddress server = new InetSocketAddress("127.0.0.1", port);
        Thread idle = Thread.ofVirtual().start(() -> stayIdle(server, 2_000));
        Thread.sleep(200);                     // let A connect first

        long start = System.nanoTime();
        try (Socket b = new Socket()) {
            b.connect(server, 2_000);
            b.setSoTimeout(10_000);
            PrintWriter out = new PrintWriter(b.getOutputStream(), true,
                    StandardCharsets.UTF_8);
            BufferedReader in = new BufferedReader(new InputStreamReader(
                    b.getInputStream(), StandardCharsets.UTF_8));
            out.println("from B");
            String reply = in.readLine();
            long ms = (System.nanoTime() - start) / 1_000_000;
            System.out.println("B got '" + reply + "' after about "
                    + (ms / 100 * 100) + " ms");
        }
        idle.join();
    }

    private static void stayIdle(InetSocketAddress server, long millis) {
        try (Socket a = new Socket()) {
            a.connect(server, 2_000);
            System.out.println("A connected and stays idle for " + millis + " ms");
            Thread.sleep(millis);
        } catch (IOException | InterruptedException e) {
            System.out.println("A failed: " + e);
        }
    }
}
