package com.net.ch1;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

/** Sends each argument after host and port as a line and prints the reply. */
public class EchoClient {

    public static void main(String[] args) throws IOException {
        String host = args[0];
        int port = Integer.parseInt(args[1]);
        try (Socket socket = new Socket()) {                // socket()
            socket.connect(new InetSocketAddress(host, port), 2_000); // connect()
            socket.setSoTimeout(5_000);                     // limit for each read
            System.out.println("Connected " + socket.getLocalSocketAddress()
                    + " -> " + socket.getRemoteSocketAddress());
            BufferedReader in = new BufferedReader(new InputStreamReader(
                    socket.getInputStream(), StandardCharsets.UTF_8));
            PrintWriter out = new PrintWriter(socket.getOutputStream(), true,
                    StandardCharsets.UTF_8);
            for (int i = 2; i < args.length; i++) {
                out.println(args[i]);                       // write()
                System.out.println("Reply: " + in.readLine()); // read()
            }
        }                                                   // close()
    }
}
