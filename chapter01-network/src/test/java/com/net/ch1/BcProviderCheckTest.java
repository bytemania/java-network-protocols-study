package com.net.ch1;

import static org.assertj.core.api.Assertions.assertThat;

import java.security.Security;
import org.bouncycastle.jce.provider.BouncyCastleProvider;
import org.bouncycastle.jsse.provider.BouncyCastleJsseProvider;
import org.junit.jupiter.api.Test;

class BcProviderCheckTest {

    @Test
    void providersRegister() {
        Security.addProvider(new BouncyCastleProvider());
        Security.addProvider(new BouncyCastleJsseProvider());
        assertThat(Security.getProvider("BC")).isNotNull();
        assertThat(Security.getProvider("BCJSSE")).isNotNull();
    }
}
