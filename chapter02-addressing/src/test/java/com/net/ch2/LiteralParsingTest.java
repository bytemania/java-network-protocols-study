package com.net.ch2;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class LiteralParsingTest {

    @Test
    void parsersAgreeOnDecimalForms() {
        assertThat(LiteralParsing.java("127.0.0.1")).isEqualTo("127.0.0.1");
        assertThat(LiteralParsing.posix("127.0.0.1")).isEqualTo("127.0.0.1");

        assertThat(LiteralParsing.java("127.1")).isEqualTo("127.0.0.1");
        assertThat(LiteralParsing.posix("127.1")).isEqualTo("127.0.0.1");

        assertThat(LiteralParsing.java("2130706433")).isEqualTo("127.0.0.1");
        assertThat(LiteralParsing.posix("2130706433")).isEqualTo("127.0.0.1");

        assertThat(LiteralParsing.java("1.2.3")).isEqualTo("1.2.0.3");
        assertThat(LiteralParsing.posix("1.2.3")).isEqualTo("1.2.0.3");
    }

    @Test
    void parsersDisagreeOnOctalHexAndIpv4Mapped() {
        assertThat(LiteralParsing.java("0177.0.0.1")).isEqualTo("177.0.0.1");
        assertThat(LiteralParsing.posix("0177.0.0.1")).isEqualTo("127.0.0.1");

        assertThat(LiteralParsing.java("0x7f.0.0.1")).isEqualTo("rejected");
        assertThat(LiteralParsing.posix("0x7f.0.0.1")).isEqualTo("127.0.0.1");

        assertThat(LiteralParsing.java("::ffff:127.0.0.1")).isEqualTo("127.0.0.1");
        assertThat(LiteralParsing.posix("::ffff:127.0.0.1")).isEqualTo("rejected");
    }
}
