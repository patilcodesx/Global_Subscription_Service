package com.subscriptionBilling.shopcardd.security.crypto;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import java.util.Base64;

@Slf4j
@Service
public class EncryptionService {

    private static final String ALGORITHM = "AES";

    private final SecretKeySpec secretKeySpec;

    public EncryptionService(@Value("${security.master-key}") String masterKey) {

        if (masterKey == null || masterKey.length() < 16) {
            throw new IllegalStateException(
                    "Master key must be at least 16 characters"
            );
        }

        byte[] keyBytes = masterKey.substring(0, 16).getBytes();
        this.secretKeySpec = new SecretKeySpec(keyBytes, ALGORITHM);
    }

    public String encrypt(String value) {

        try {

            Cipher cipher = Cipher.getInstance(ALGORITHM);

            cipher.init(Cipher.ENCRYPT_MODE, secretKeySpec);

            byte[] encryptedBytes = cipher.doFinal(value.getBytes());

            return Base64.getEncoder().encodeToString(encryptedBytes);

        } catch (Exception ex) {

            log.error("Encryption error", ex);

            throw new RuntimeException("Encryption failed");
        }
    }

    public String decrypt(String encryptedValue) {

        try {

            Cipher cipher = Cipher.getInstance(ALGORITHM);

            cipher.init(Cipher.DECRYPT_MODE, secretKeySpec);

            byte[] decodedBytes = Base64.getDecoder().decode(encryptedValue);

            byte[] decryptedBytes = cipher.doFinal(decodedBytes);

            return new String(decryptedBytes);

        } catch (Exception ex) {

            log.error("Decryption error", ex);

            throw new RuntimeException("Decryption failed");
        }
    }
}