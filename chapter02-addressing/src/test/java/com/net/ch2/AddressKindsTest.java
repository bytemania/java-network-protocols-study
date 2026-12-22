package com.net.ch2;

import static org.assertj.core.api.Assertions.assertThat;

import java.net.InetAddress;
import org.junit.jupiter.api.Test;

class AddressKindsTest {

    @Test
    void jdkPredicatesMatchExpectedRanges() {
        assertThat(InetAddress.ofLiteral("127.0.0.1").isLoopbackAddress()).isTrue();
        assertThat(InetAddress.ofLiteral("::1").isLoopbackAddress()).isTrue();

        assertThat(InetAddress.ofLiteral("0.0.0.0").isAnyLocalAddress()).isTrue();
        assertThat(InetAddress.ofLiteral("::").isAnyLocalAddress()).isTrue();

        assertThat(InetAddress.ofLiteral("169.254.10.1").isLinkLocalAddress()).isTrue();
        assertThat(InetAddress.ofLiteral("fe80::1").isLinkLocalAddress()).isTrue();

        assertThat(InetAddress.ofLiteral("10.1.2.3").isSiteLocalAddress()).isTrue();
        assertThat(InetAddress.ofLiteral("172.16.5.4").isSiteLocalAddress()).isTrue();
        assertThat(InetAddress.ofLiteral("192.168.1.9").isSiteLocalAddress()).isTrue();
        assertThat(InetAddress.ofLiteral("fec0::1").isSiteLocalAddress()).isTrue();

        // ULA (fc00::/7) and CGNAT (100.64.0.0/10) are not flagged by JDK predicates
        assertThat(InetAddress.ofLiteral("100.64.0.1").isSiteLocalAddress()).isFalse();
        assertThat(InetAddress.ofLiteral("fd12:3456::1").isSiteLocalAddress()).isFalse();

        assertThat(InetAddress.ofLiteral("224.0.0.251").isMulticastAddress()).isTrue();
    }

    @Test
    void markFormatsBooleans() {
        assertThat(AddressKinds.mark(true)).isEqualTo("yes");
        assertThat(AddressKinds.mark(false)).isEqualTo("-");
    }
}
