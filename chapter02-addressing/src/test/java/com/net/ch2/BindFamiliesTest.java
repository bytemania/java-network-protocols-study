package com.net.ch2;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.IOException;
import java.net.ConnectException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.Socket;
import org.junit.jupiter.api.Test;

class BindFamiliesTest {

    @Test
    void wildcardAcceptsBothFamilies() throws IOException {
        try (ServerSocket any = new ServerSocket(0)) {
            int port = any.getLocalPort();
            assertThatCode(() -> connect("127.0.0.1", port)).doesNotThrowAnyException();
            assertThatCode(() -> connect("::1", port)).doesNotThrowAnyException();
        }
    }

    @Test
    void ipv4LoopbackRefusesIpv6Client() throws IOException {
        try (ServerSocket v4 = new ServerSocket(0, 50,
                InetAddress.ofLiteral("127.0.0.1"))) {
            int port = v4.getLocalPort();
            assertThatCode(() -> connect("127.0.0.1", port)).doesNotThrowAnyException();
            assertThatThrownBy(() -> connect("::1", port))
                    .isInstanceOf(ConnectException.class);
        }
    }

    private static void connect(String literal, int port) throws IOException {
        try (Socket s = new Socket()) {
            s.connect(new InetSocketAddress(InetAddress.ofLiteral(literal), port), 1_000);
        }
    }
}
