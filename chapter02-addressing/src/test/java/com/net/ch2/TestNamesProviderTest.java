package com.net.ch2;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.net.InetAddress;
import java.net.UnknownHostException;
import java.net.spi.InetAddressResolverProvider;
import java.util.ServiceLoader;
import org.junit.jupiter.api.Test;

class TestNamesProviderTest {

    @Test
    void providerIsDiscoverableByServiceLoader() {
        assertThat(ServiceLoader.load(InetAddressResolverProvider.class))
                .anySatisfy(p -> {
                    assertThat(p).isInstanceOf(TestNamesProvider.class);
                    assertThat(p.name()).isEqualTo("test names");
                });
    }

    @Test
    void spiResolvesRegisteredTestNames() throws Exception {
        int before = TestNamesProvider.LOOKUPS.get();

        InetAddress[] echo = InetAddress.getAllByName("echo.test");
        assertThat(echo).extracting(InetAddress::getHostAddress)
                .containsExactly("127.0.0.1", "0:0:0:0:0:0:0:1");

        assertThat(InetAddress.getByName("api.test").getHostAddress())
                .isEqualTo("203.0.113.10");
        assertThat(InetAddress.getByName("internal.test").getHostAddress())
                .isEqualTo("10.0.0.5");

        assertThat(InetAddress.getAllByName("mixed.test"))
                .extracting(InetAddress::getHostAddress)
                .containsExactly("203.0.113.11", "127.0.0.1");

        assertThat(InetAddress.getByName("rebind.test").getHostAddress())
                .isEqualTo("203.0.113.12");

        assertThatThrownBy(() -> InetAddress.getByName("missing.test"))
                .isInstanceOf(UnknownHostException.class);

        assertThat(TestNamesProvider.LOOKUPS.get()).isGreaterThan(before);
    }
}
