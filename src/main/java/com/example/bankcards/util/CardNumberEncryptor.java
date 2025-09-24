package com.example.bankcards.util;

import com.example.bankcards.exception.CryptoException;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

@Component
public class CardNumberEncryptor {

    private final String secretKey;
    private final String initVector;
    private SecretKeySpec secretKeySpec;
    private IvParameterSpec ivParameterSpec;

    public CardNumberEncryptor(@Value("${app.crypto.secret-key}") String secretKey,
                               @Value("${app.crypto.iv}") String initVector) {
        this.secretKey = secretKey;
        this.initVector = initVector;
    }

    @PostConstruct
    void init() {
        byte[] keyBytes = Base64.getDecoder().decode(secretKey);
        byte[] ivBytes = Base64.getDecoder().decode(initVector);
        this.secretKeySpec = new SecretKeySpec(keyBytes, "AES");
        this.ivParameterSpec = new IvParameterSpec(ivBytes);
    }

    public String encrypt(String value) {
        try {
            Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
            cipher.init(Cipher.ENCRYPT_MODE, secretKeySpec, ivParameterSpec);
            byte[] encrypted = cipher.doFinal(value.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(encrypted);
        } catch (Exception e) {
            throw new CryptoException("Failed to encrypt card number", e);
        }
    }

    public String decrypt(String encrypted) {
        try {
            Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
            cipher.init(Cipher.DECRYPT_MODE, secretKeySpec, ivParameterSpec);
            byte[] decoded = Base64.getDecoder().decode(encrypted);
            byte[] original = cipher.doFinal(decoded);
            return new String(original, StandardCharsets.UTF_8);
        } catch (Exception e) {
            throw new CryptoException("Failed to decrypt card number", e);
        }
    }
}
