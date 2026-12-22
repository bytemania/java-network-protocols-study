package com.net.ch1;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

/** A line-echo server that serves one client at a time. */
public class EchoServer {

    public static void main(String[] args) throws IOException {
        int port = args.length > 0 ? Integer.parseInt(args[0]) : 7070;
        InetAddress loopback = InetAddress.getLoopbackAddress();
        // socket() + bind() + listen(), with a backlog of 50 connections
        try (ServerSocket server = new ServerSocket(port, 50, loopback)) {
            System.out.println("Listening on " + server.getLocalSocketAddress());
            while (true) {
                // accept() blocks until a client has completed the handshake
                try (Socket client = server.accept()) {
                    System.out.println("Accepted " + client.getRemoteSocketAddress()
                            + " on " + client.getLocalSocketAddress());
                    int lines = serve(client);
                    System.out.println("Closed after " + lines + " line(s)");
                }
            }
        }
    }

    static int serve(Socket client) throws IOException {
        BufferedReader in = new BufferedReader(new InputStreamReader(
                client.getInputStream(), StandardCharsets.UTF_8));
        PrintWriter out = new PrintWriter(client.getOutputStream(), true,
                StandardCharsets.UTF_8);
        int lines = 0;
        String line;
        while ((line = in.readLine()) != null) {   // null: the client closed
            out.println("echo: " + line);
            lines++;
        }
        return lines;
    }
}
