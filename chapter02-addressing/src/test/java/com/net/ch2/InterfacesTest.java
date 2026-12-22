package com.net.ch2;

import static org.assertj.core.api.Assertions.assertThat;

import java.net.InetAddress;
import org.junit.jupiter.api.Test;

class InterfacesTest {

    @Test
    void classifiesAddressKinds() {
        assertThat(Interfaces.kind(InetAddress.ofLiteral("169.254.1.1")))
                .isEqualTo("IPv4 link-local");
        assertThat(Interfaces.kind(InetAddress.ofLiteral("fe80::1")))
                .isEqualTo("IPv6 link-local");
        assertThat(Interfaces.kind(InetAddress.ofLiteral("192.168.1.10")))
                .isEqualTo("IPv4 private");
        assertThat(Interfaces.kind(InetAddress.ofLiteral("10.0.0.1")))
                .isEqualTo("IPv4 private");
        assertThat(Interfaces.kind(InetAddress.ofLiteral("fd12:3456::1")))
                .isEqualTo("IPv6 unique local");
        assertThat(Interfaces.kind(InetAddress.ofLiteral("198.51.100.1")))
                .isEqualTo("IPv4 global");
        assertThat(Interfaces.kind(InetAddress.ofLiteral("2001:db8::1")))
                .isEqualTo("IPv6 global");
    }
}
