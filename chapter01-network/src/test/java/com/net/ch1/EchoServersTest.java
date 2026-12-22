package com.net.ch1;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;

class EchoServersTest {

    @Test
    void echoServerEchoesLines() throws Exception {
        InetAddress loopback = InetAddress.getLoopbackAddress();
        try (ServerSocket server = new ServerSocket(0, 5, loopback)) {
            int port = server.getLocalPort();
            Thread worker = Thread.ofVirtual().start(() -> {
                try (Socket client = server.accept()) {
                    EchoServer.serve(client);
                } catch (IOException ignored) {
                }
            });

            try (Socket s = new Socket(loopback, port)) {
                s.setSoTimeout(2_000);
                PrintWriter out = new PrintWriter(s.getOutputStream(), true,
                        StandardCharsets.UTF_8);
                BufferedReader in = new BufferedReader(new InputStreamReader(
                        s.getInputStream(), StandardCharsets.UTF_8));
                out.println("hello");
                assertThat(in.readLine()).isEqualTo("echo: hello");
                out.println("world");
                assertThat(in.readLine()).isEqualTo("echo: world");
            }
            worker.join(2_000);
        }
    }

    @Test
    void hardenedReadLineEnforcesLimit() throws Exception {
        byte[] normal = "short line\r\n".getBytes(StandardCharsets.UTF_8);
        assertThat(HardenedEchoServer.readLine(new ByteArrayInputStream(normal)))
                .isEqualTo("short line");

        assertThat(HardenedEchoServer.readLine(new ByteArrayInputStream(new byte[0])))
                .isNull();

        byte[] tooLong = ("a".repeat(HardenedEchoServer.MAX_LINE + 1) + "\n")
                .getBytes(StandardCharsets.UTF_8);
        assertThatThrownBy(() ->
                HardenedEchoServer.readLine(new ByteArrayInputStream(tooLong)))
                .isInstanceOf(IOException.class)
                .hasMessageContaining("longer than " + HardenedEchoServer.MAX_LINE);
    }
}
