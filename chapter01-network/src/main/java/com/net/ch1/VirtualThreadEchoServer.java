package com.net.ch1;

import java.io.IOException;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;

/** The echo server with one virtual thread per connection. */
public class VirtualThreadEchoServer {

    public static void main(String[] args) throws IOException {
        int port = args.length > 0 ? Integer.parseInt(args[0]) : 7070;
        InetAddress loopback = InetAddress.getLoopbackAddress();
        try (ServerSocket server = new ServerSocket(port, 50, loopback)) {
            System.out.println("Listening on " + server.getLocalSocketAddress());
            while (true) {
                Socket client = server.accept();
                Thread.ofVirtual().start(() -> handle(client));
            }
        }
    }

    private static void handle(Socket client) {
        try (client) {
            int lines = EchoServer.serve(client);
            System.out.println("Closed " + client.getRemoteSocketAddress()
                    + " after " + lines + " line(s)");
        } catch (IOException e) {
            System.out.println("Failed " + client.getRemoteSocketAddress()
                    + ": " + e.getMessage());
        }
    }
}
