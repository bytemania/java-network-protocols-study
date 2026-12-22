package com.net.ch2;

import java.net.InetAddress;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.HexFormat;
import java.util.List;
import org.bouncycastle.crypto.digests.SHA256Digest;
import org.bouncycastle.crypto.macs.HMac;
import org.bouncycastle.crypto.params.KeyParameter;

/** Replaces client addresses in logs with keyed pseudonyms (Bouncy Castle HMAC). */
public class AddressPseudonyms {

    static void main() {
        // RFC 4231, test case 2: checks the HMAC-SHA-256 of Bouncy Castle
        byte[] tag = hmac("Jefe".getBytes(StandardCharsets.US_ASCII),
                "what do ya want for nothing?".getBytes(StandardCharsets.US_ASCII));
        String expected = "5bdcc146bf60754e6a042426089575c7"
                + "5a003f089d2739839dec58b964ec3843";
        IO.println("RFC 4231 test case 2: "
                + HexFormat.of().formatHex(tag).equals(expected));

        // A fixed key for a repeatable example; keep the real one in a key store
        byte[] key = HexFormat.of().parseHex("000102030405060708090a0b0c0d0e0f"
                + "101112131415161718191a1b1c1d1e1f");
        byte[] otherKey = HexFormat.of().parseHex("ff".repeat(32));
        for (String client : List.of("203.0.113.17", "203.0.113.200",
                "198.51.100.17", "2001:db8:abcd:12::5", "2001:db8:abcd:99::7")) {
            IO.println("%-20s -> %s  (other key: %s)".formatted(client,
                    pseudonym(key, client), pseudonym(otherKey, client)));
        }
    }

    /** Keeps the network (/24 or /48), drops the host part, then applies the HMAC. */
    static String pseudonym(byte[] key, String client) {
        byte[] address = InetAddress.ofLiteral(client).getAddress();
        byte[] network = Arrays.copyOf(address, address.length == 4 ? 3 : 6);
        byte[] tag = hmac(key, network);
        return "ip-" + HexFormat.of().formatHex(tag, 0, 8);   // 64 bits are enough
    }

    static byte[] hmac(byte[] key, byte[] data) {
        HMac mac = new HMac(new SHA256Digest());
        mac.init(new KeyParameter(key));
        mac.update(data, 0, data.length);
        byte[] out = new byte[mac.getMacSize()];
        mac.doFinal(out, 0);
        return out;
    }
}
