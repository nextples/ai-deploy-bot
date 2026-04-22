package org.nextples.gitlabauthservice.infrastructure.crypto;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.nextples.gitlabauthservice.config.GitlabAuthProperties;

class AesGcmTokenCryptoTest {

    @Test
    void shouldAcceptQuotedEncryptionKeyFromEnvFile() {
        GitlabAuthProperties properties = new GitlabAuthProperties();
        properties.getCrypto().setEncryptionKey("\"MDEyMzQ1Njc4OWFiY2RlZjAxMjM0NTY3ODlhYmNkZWY=\"");

        AesGcmTokenCrypto tokenCrypto = new AesGcmTokenCrypto(properties);
        tokenCrypto.init();

        String encryptedValue = tokenCrypto.encrypt("gitlab-token");

        assertThat(tokenCrypto.decrypt(encryptedValue)).isEqualTo("gitlab-token");
    }
}
