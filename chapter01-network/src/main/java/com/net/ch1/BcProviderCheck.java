package com.net.ch1;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.Provider;
import java.security.Security;
import java.util.HexFormat;
import org.bouncycastle.jce.provider.BouncyCastleProvider;
import org.bouncycastle.jsse.provider.BouncyCastleJsseProvider;

/** Registers the Bouncy Castle providers and checks that both answer. */
public class BcProviderCheck {

    public static void main(String[] args) throws Exception {
        // Added at the end of the list: the JDK providers keep their priority
        Security.addProvider(new BouncyCastleProvider());
        Security.addProvider(new BouncyCastleJsseProvider());

        for (String name : new String[] {"BC", "BCJSSE"}) {
            Provider p = Security.getProvider(name);
            System.out.println(name + ": " + p.getInfo());
        }

        // SHA3-256("abc") from FIPS 202, computed by the BC provider
        MessageDigest sha3 = MessageDigest.getInstance("SHA3-256", "BC");
        byte[] digest = sha3.digest("abc".getBytes(StandardCharsets.US_ASCII));
        String expected = "3a985da74fe225b2045c172d6bd390bd"
                + "855f086e3e9d525b46bfe24511431532";
        System.out.println("SHA3-256 from " + sha3.getProvider().getName()
                + " matches FIPS 202: "
                + HexFormat.of().formatHex(digest).equals(expected));
    }
}
