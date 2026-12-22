package com.net.ch1;

import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.security.Security;
import org.bouncycastle.jce.provider.BouncyCastleProvider;
import org.bouncycastle.jsse.provider.BouncyCastleJsseProvider;
import org.junit.jupiter.api.Test;

class BcProviderCheckTest {

    @Test
    void providersRegister() {
        Security.addProvider(new BouncyCastleProvider());
        Security.addProvider(new BouncyCastleJsseProvider());
        assertNotNull(Security.getProvider("BC"));
        assertNotNull(Security.getProvider("BCJSSE"));
    }
}
