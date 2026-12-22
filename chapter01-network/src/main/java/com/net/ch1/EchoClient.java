package com.net.ch1;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;

/** Sends each argument after host and port as a line and prints the reply. */
public class EchoClient {

    static void main(String[] args) throws IOException {
        String host = args.length > 0 ? args[0] : "127.0.0.1";
        int port = args.length > 1 ? Integer.parseInt(args[1]) : 7070;
        List<String> lines = args.length > 2
                ? Arrays.asList(args).subList(2, args.length)
                : List.of("hello, network", "second line");
        try (Socket socket = new Socket()) {                // socket()
            socket.connect(new InetSocketAddress(host, port), 2_000); // connect()
            socket.setSoTimeout(5_000);                     // limit for each read
            IO.println("Connected " + socket.getLocalSocketAddress()
                    + " -> " + socket.getRemoteSocketAddress());
            BufferedReader in = new BufferedReader(new InputStreamReader(
                    socket.getInputStream(), StandardCharsets.UTF_8));
            PrintWriter out = new PrintWriter(socket.getOutputStream(), true,
                    StandardCharsets.UTF_8);
            for (String line : lines) {
                out.println(line);                          // write()
                IO.println("Reply: " + in.readLine());      // read()
            }
        }                                                   // close()
    }
}
