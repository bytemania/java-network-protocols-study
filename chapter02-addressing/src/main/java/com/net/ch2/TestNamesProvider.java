package com.net.ch2;

import java.net.InetAddress;
import java.net.UnknownHostException;
import java.net.spi.InetAddressResolver;
import java.net.spi.InetAddressResolverProvider;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Stream;

/** A resolver for names ending in .test; other names go to the built-in one. */
public class TestNamesProvider extends InetAddressResolverProvider {

    static final AtomicInteger LOOKUPS = new AtomicInteger();

    static final Map<String, List<String>> NAMES = Map.of(
            "echo.test", List.of("127.0.0.1", "::1"),
            "api.test", List.of("203.0.113.10"),
            "internal.test", List.of("10.0.0.5"),
            "mixed.test", List.of("203.0.113.11", "127.0.0.1"));

    /** rebind.test answers a public address, then the loopback, in turn. */
    static final AtomicInteger REBIND = new AtomicInteger();

    @Override
    public InetAddressResolver get(Configuration configuration) {
        InetAddressResolver builtin = configuration.builtinResolver();
        return new InetAddressResolver() {
            @Override
            public Stream<InetAddress> lookupByName(String host, LookupPolicy policy)
                    throws UnknownHostException {
                if (!host.endsWith(".test")) {
                    return builtin.lookupByName(host, policy);
                }
                LOOKUPS.incrementAndGet();
                if (host.equals("rebind.test")) {
                    String a = REBIND.getAndIncrement() % 2 == 0
                            ? "203.0.113.12" : "127.0.0.1";
                    return Stream.of(InetAddress.ofLiteral(a));
                }
                List<String> found = NAMES.get(host);
                if (found == null) {
                    throw new UnknownHostException(host);
                }
                return found.stream().map(InetAddress::ofLiteral);
            }

            @Override
            public String lookupByAddress(byte[] addr) throws UnknownHostException {
                return builtin.lookupByAddress(addr);
            }
        };
    }

    @Override
    public String name() {
        return "test names";
    }
}
