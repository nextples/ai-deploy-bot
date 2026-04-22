package org.nextples.gitlabauthservice.infrastructure.crypto;

import jakarta.annotation.PostConstruct;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.SecureRandom;
import java.util.Base64;
import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import org.nextples.gitlabauthservice.config.GitlabAuthProperties;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

@Component
public class AesGcmTokenCrypto implements TokenCrypto {

    private static final String ALGORITHM = "AES/GCM/NoPadding";
    private static final int IV_LENGTH = 12;
    private static final int TAG_LENGTH_BITS = 128;

    private final GitlabAuthProperties properties;
    private final SecureRandom secureRandom = new SecureRandom();
    private SecretKeySpec secretKeySpec;

    public AesGcmTokenCrypto(GitlabAuthProperties properties) {
        this.properties = properties;
    }

    @PostConstruct
    void init() {
        byte[] key = Base64.getDecoder().decode(normalizeEncryptionKey(properties.getCrypto().getEncryptionKey()));
        if (key.length != 32) {
            throw new IllegalStateException("gitlab-auth.crypto.encryption-key must be a base64 encoded 32-byte key");
        }
        this.secretKeySpec = new SecretKeySpec(key, "AES");
    }

    @Override
    public String encrypt(String rawValue) {
        if (!StringUtils.hasText(rawValue)) {
            return null;
        }
        byte[] iv = new byte[IV_LENGTH];
        secureRandom.nextBytes(iv);
        try {
            Cipher cipher = Cipher.getInstance(ALGORITHM);
            cipher.init(Cipher.ENCRYPT_MODE, secretKeySpec, new GCMParameterSpec(TAG_LENGTH_BITS, iv));
            byte[] encrypted = cipher.doFinal(rawValue.getBytes(StandardCharsets.UTF_8));
            ByteBuffer buffer = ByteBuffer.allocate(iv.length + encrypted.length);
            buffer.put(iv);
            buffer.put(encrypted);
            return Base64.getEncoder().encodeToString(buffer.array());
        } catch (GeneralSecurityException exception) {
            throw new TokenCryptoException("Failed to encrypt GitLab token", exception);
        }
    }

    @Override
    public String decrypt(String encryptedValue) {
        if (!StringUtils.hasText(encryptedValue)) {
            return null;
        }
        byte[] payload = Base64.getDecoder().decode(encryptedValue);
        ByteBuffer buffer = ByteBuffer.wrap(payload);
        byte[] iv = new byte[IV_LENGTH];
        buffer.get(iv);
        byte[] encrypted = new byte[buffer.remaining()];
        buffer.get(encrypted);
        try {
            Cipher cipher = Cipher.getInstance(ALGORITHM);
            cipher.init(Cipher.DECRYPT_MODE, secretKeySpec, new GCMParameterSpec(TAG_LENGTH_BITS, iv));
            return new String(cipher.doFinal(encrypted), StandardCharsets.UTF_8);
        } catch (GeneralSecurityException exception) {
            throw new TokenCryptoException("Failed to decrypt GitLab token", exception);
        }
    }

    private String normalizeEncryptionKey(String rawValue) {
        if (!StringUtils.hasText(rawValue)) {
            throw new IllegalStateException("gitlab-auth.crypto.encryption-key must not be blank");
        }

        String normalizedValue = rawValue.trim();
        if (normalizedValue.length() >= 2) {
            char firstCharacter = normalizedValue.charAt(0);
            char lastCharacter = normalizedValue.charAt(normalizedValue.length() - 1);
            if ((firstCharacter == '"' && lastCharacter == '"')
                    || (firstCharacter == '\'' && lastCharacter == '\'')) {
                normalizedValue = normalizedValue.substring(1, normalizedValue.length() - 1).trim();
            }
        }

        return normalizedValue;
    }
}
