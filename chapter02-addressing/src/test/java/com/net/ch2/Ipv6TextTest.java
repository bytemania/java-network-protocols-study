package com.net.ch2;

import static org.assertj.core.api.Assertions.assertThat;

import java.net.Inet4Address;
import java.net.InetAddress;
import org.junit.jupiter.api.Test;

class Ipv6TextTest {

    @Test
    void formatsCanonicalRfc5952() {
        assertThat(format("2001:0DB8:0000:0000:0000:0000:0000:0001"))
                .isEqualTo("2001:db8::1");
        assertThat(format("2001:db8:0:0:1:0:0:1"))
                .isEqualTo("2001:db8::1:0:0:1");
        assertThat(format("2001:db8::abcd:0:0:0:1"))
                .isEqualTo("2001:db8:0:abcd::1");
        assertThat(format("::1")).isEqualTo("::1");
        assertThat(format("::")).isEqualTo("::");
        assertThat(format("2001:db8:0:1:1:1:1:1"))
                .isEqualTo("2001:db8:0:1:1:1:1:1");
    }

    @Test
    void ipv4MappedBecomesInet4Address() {
        InetAddress mapped = InetAddress.ofLiteral("::ffff:192.0.2.1");
        assertThat(mapped).isInstanceOf(Inet4Address.class);
        assertThat(mapped.getHostAddress()).isEqualTo("192.0.2.1");
    }

    private static String format(String literal) {
        return Ipv6Text.rfc5952(InetAddress.ofLiteral(literal).getAddress());
    }
}
