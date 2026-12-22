package com.net.ch2;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.charset.StandardCharsets;
import java.util.HexFormat;
import org.junit.jupiter.api.Test;

class AddressPseudonymsTest {

    @Test
    void matchesRfc4231TestCase2() {
        byte[] tag = AddressPseudonyms.hmac(
                "Jefe".getBytes(StandardCharsets.US_ASCII),
                "what do ya want for nothing?".getBytes(StandardCharsets.US_ASCII));
        assertThat(HexFormat.of().formatHex(tag))
                .isEqualTo("5bdcc146bf60754e6a042426089575c7"
                        + "5a003f089d2739839dec58b964ec3843");
    }

    @Test
    void groupsByNetworkPrefixAndChangesWithKey() {
        byte[] key = HexFormat.of().parseHex("000102030405060708090a0b0c0d0e0f"
                + "101112131415161718191a1b1c1d1e1f");
        byte[] otherKey = HexFormat.of().parseHex("ff".repeat(32));

        String p1 = AddressPseudonyms.pseudonym(key, "203.0.113.17");
        String p2 = AddressPseudonyms.pseudonym(key, "203.0.113.200");
        String pOtherNet = AddressPseudonyms.pseudonym(key, "198.51.100.17");

        assertThat(p1).isEqualTo("ip-4e3cc128d8206642");
        assertThat(p2).isEqualTo(p1);
        assertThat(pOtherNet).isNotEqualTo(p1);
        assertThat(AddressPseudonyms.pseudonym(otherKey, "203.0.113.17"))
                .isNotEqualTo(p1);

        String v6a = AddressPseudonyms.pseudonym(key, "2001:db8:abcd:12::5");
        String v6b = AddressPseudonyms.pseudonym(key, "2001:db8:abcd:99::7");
        assertThat(v6a).isEqualTo("ip-2ea3b212b95016ca");
        assertThat(v6b).isEqualTo(v6a);
    }
}
