package com.net.ch2;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;

class ResolverCacheTest {

    @Test
    void positiveCacheTtlControlsResolverCallCount() throws Exception {
        String withCache = runWithTtl("30");
        assertThat(withCache)
                .contains("networkaddress.cache.ttl=30")
                .contains("resolver calls: 2");

        String withoutCache = runWithTtl("0");
        assertThat(withoutCache)
                .contains("networkaddress.cache.ttl=0")
                .contains("resolver calls: 4");
    }

    private static String runWithTtl(String ttl) throws Exception {
        String javaBin = Path.of(System.getProperty("java.home"), "bin", "java").toString();
        String cp = System.getProperty("java.class.path");
        Process process = new ProcessBuilder(
                javaBin, "-cp", cp, "com.net.ch2.ResolverCache", ttl)
                .redirectErrorStream(true)
                .start();
        String output = new String(process.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        assertThat(process.waitFor()).isZero();
        return output;
    }
}
