package com.net.ch2;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;

class SafeTargetTest {

    @Test
    void allowsPublicAndRejectsInternalAddresses() throws Exception {
        assertThat(SafeTarget.check("api.test").getHostAddress())
                .isEqualTo("203.0.113.10");
        assertThat(SafeTarget.check("0177.0.0.1").getHostAddress())
                .isEqualTo("177.0.0.1");

        assertThatThrownBy(() -> SafeTarget.check("internal.test"))
                .isInstanceOf(SecurityException.class)
                .hasMessage("rejected, 10.0.0.5 is in 10.0.0.0/8");

        assertThatThrownBy(() -> SafeTarget.check("mixed.test"))
                .isInstanceOf(SecurityException.class)
                .hasMessage("rejected, 127.0.0.1 is in 127.0.0.0/8");

        assertThatThrownBy(() -> SafeTarget.check("2130706433"))
                .isInstanceOf(SecurityException.class)
                .hasMessage("rejected, 127.0.0.1 is in 127.0.0.0/8");

        assertThatThrownBy(() -> SafeTarget.check("169.254.169.254"))
                .isInstanceOf(SecurityException.class)
                .hasMessageContaining("169.254.0.0/16");

        assertThatThrownBy(() -> SafeTarget.check("fd12:3456::1"))
                .isInstanceOf(SecurityException.class)
                .hasMessageContaining("fc00::/7");

        assertThatThrownBy(() -> SafeTarget.check("fe80::1"))
                .isInstanceOf(SecurityException.class)
                .hasMessageContaining("fe80::/10");
    }

    @Test
    void demonstratesDnsRebindingInFreshJvm() throws Exception {
        String javaBin = Path.of(System.getProperty("java.home"), "bin", "java").toString();
        String cp = System.getProperty("java.class.path");
        Process process = new ProcessBuilder(javaBin, "-cp", cp, "com.net.ch2.SafeTarget")
                .redirectErrorStream(true)
                .start();
        String output = new String(process.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        assertThat(process.waitFor()).isZero();
        assertThat(output)
                .contains("rebind.test: checked 203.0.113.12, a second lookup gives 127.0.0.1");
    }
}
