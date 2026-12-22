package com.net.ch1;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketTimeoutException;
import java.nio.charset.StandardCharsets;

/** The echo server with three first defences: loopback, idle limit, line limit. */
public class HardenedEchoServer {

    static final int MAX_LINE = 1024;        // bytes, without the line feed
    static final int IDLE_MILLIS = 10_000;   // longest wait for the next byte

    static void main(String[] args) throws IOException {
        int port = args.length > 0 ? Integer.parseInt(args[0]) : 7070;
        // Reachable only from this machine until the channel is protected
        InetAddress loopback = InetAddress.getLoopbackAddress();
        try (ServerSocket server = new ServerSocket(port, 50, loopback)) {
            IO.println("Listening on " + server.getLocalSocketAddress());
            while (true) {
                Socket client = server.accept();
                Thread.ofVirtual().start(() -> handle(client));
            }
        }
    }

    private static void handle(Socket client) {
        try (client) {
            client.setSoTimeout(IDLE_MILLIS);
            InputStream in = client.getInputStream();
            OutputStream out = client.getOutputStream();
            String line;
            while ((line = readLine(in)) != null) {
                out.write(("echo: " + line + "\n").getBytes(StandardCharsets.UTF_8));
            }
        } catch (SocketTimeoutException e) {
            IO.println("Dropped idle " + client.getRemoteSocketAddress());
        } catch (IOException e) {
            IO.println("Dropped " + client.getRemoteSocketAddress()
                    + ": " + e.getMessage());
        }
    }

    /** Reads up to a line feed; null at end of stream; rejects long lines. */
    static String readLine(InputStream in) throws IOException {
        ByteArrayOutputStream line = new ByteArrayOutputStream();
        int b;
        while ((b = in.read()) != -1 && b != '\n') {
            if (line.size() == MAX_LINE) {
                throw new IOException("line longer than " + MAX_LINE + " bytes");
            }
            line.write(b);
        }
        if (b == -1 && line.size() == 0) {
            return null;
        }
        return line.toString(StandardCharsets.UTF_8).stripTrailing();
    }
}
