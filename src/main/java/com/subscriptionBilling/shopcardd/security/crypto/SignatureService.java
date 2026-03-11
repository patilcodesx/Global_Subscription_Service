package com.subscriptionBilling.shopcardd.security.crypto;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.util.Base64;

@Slf4j
@Service
public class SignatureService {

    private static final String HMAC_ALGO = "HmacSHA256";

    public String generateSignature(String payload, String secretKey) {

        try {

            Mac mac = Mac.getInstance(HMAC_ALGO);

            SecretKeySpec keySpec =
                    new SecretKeySpec(secretKey.getBytes(), HMAC_ALGO);

            mac.init(keySpec);

            byte[] rawHmac = mac.doFinal(payload.getBytes());

            return Base64.getEncoder().encodeToString(rawHmac);

        } catch (Exception ex) {

            log.error("Error generating HMAC signature", ex);

            throw new RuntimeException("Signature generation failed");
        }
    }
}