package org.nextples.gitlabauthservice.infrastructure.crypto;

public interface TokenCrypto {

    String encrypt(String rawValue);

    String decrypt(String encryptedValue);
}
