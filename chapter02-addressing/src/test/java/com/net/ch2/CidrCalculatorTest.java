package com.net.ch2;

import static org.assertj.core.api.Assertions.assertThat;

import java.net.InetAddress;
import org.junit.jupiter.api.Test;

class CidrCalculatorTest {

    @Test
    void ipv4PrefixMembership() {
        assertThat(CidrCalculator.contains("198.51.100.0/22", "198.51.100.37")).isTrue();
        assertThat(CidrCalculator.contains("198.51.100.0/22", "198.51.103.255")).isTrue();
        assertThat(CidrCalculator.contains("198.51.100.0/22", "198.51.104.0")).isFalse();

        assertThat(CidrCalculator.contains("192.0.2.128/26", "192.0.2.130")).isTrue();
        assertThat(CidrCalculator.contains("192.0.2.128/26", "192.0.2.191")).isTrue();
        assertThat(CidrCalculator.contains("192.0.2.128/26", "192.0.2.192")).isFalse();

        assertThat(CidrCalculator.contains("0.0.0.0/0", "203.0.113.9")).isTrue();
        assertThat(CidrCalculator.contains("192.0.2.1/32", "192.0.2.1")).isTrue();
        assertThat(CidrCalculator.contains("192.0.2.1/32", "192.0.2.2")).isFalse();
    }

    @Test
    void ipv6AndCrossFamilyMembership() {
        assertThat(CidrCalculator.contains("2001:db8:abcd:12::/64", "2001:db8:abcd:12::5")).isTrue();
        assertThat(CidrCalculator.contains("2001:db8:abcd:12::/64", "2001:db8:abcd:13::5")).isFalse();
        assertThat(CidrCalculator.contains("192.0.2.0/24", "2001:db8::1")).isFalse();
        assertThat(CidrCalculator.contains("2001:db8::/32", "192.0.2.1")).isFalse();
    }

    @Test
    void intAndDottedRoundTrip() {
        int addr = CidrCalculator.toInt(InetAddress.ofLiteral("198.51.100.37").getAddress());
        int mask = -1 << (32 - 22);
        assertThat(CidrCalculator.dotted(mask)).isEqualTo("255.255.252.0");
        assertThat(CidrCalculator.dotted(addr & mask)).isEqualTo("198.51.100.0");
        assertThat(CidrCalculator.dotted((addr & mask) | ~mask)).isEqualTo("198.51.103.255");
    }
}
