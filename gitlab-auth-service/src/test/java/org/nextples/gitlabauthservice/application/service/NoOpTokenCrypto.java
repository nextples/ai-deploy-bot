package org.nextples.gitlabauthservice.application.service;

import org.nextples.gitlabauthservice.infrastructure.crypto.TokenCrypto;

class NoOpTokenCrypto implements TokenCrypto {

    @Override
    public String encrypt(String rawValue) {
        return rawValue;
    }

    @Override
    public String decrypt(String encryptedValue) {
        return encryptedValue;
    }
}
