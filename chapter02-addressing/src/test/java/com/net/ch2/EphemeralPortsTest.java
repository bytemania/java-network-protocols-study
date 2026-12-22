package com.net.ch2;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.net.InetAddress;
import java.net.ServerSocket;
import org.junit.jupiter.api.Test;

class EphemeralPortsTest {

    @Test
    void portZeroAllocatesEphemeralPorts() throws IOException {
        InetAddress loopback = InetAddress.getLoopbackAddress();
        for (int i = 0; i < 5; i++) {
            try (ServerSocket s = new ServerSocket(0, 1, loopback)) {
                assertThat(s.getLocalPort()).isBetween(1024, 65_535);
            }
        }
    }
}
