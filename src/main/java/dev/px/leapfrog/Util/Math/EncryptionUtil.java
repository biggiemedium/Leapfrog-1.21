package dev.px.leapfrog.Util.Math;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

public class EncryptionUtil {

    private static final String ALGORITHM = "AES";
    private static final String TRANSFORMATION = "AES/ECB/PKCS5Padding";
    private static final String CHARSET = "UTF-8";

    /**
     * Generates a key based on the system and user information
     * This ensures the encrypted data is tied to this specific installation
     */
    private static SecretKey generateKey() {
        try {
            String keyMaterial = System.getProperty("user.name") +
                    System.getProperty("os.name") +
                    "leapfrog_secret_key_2025";

            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(keyMaterial.getBytes(CHARSET));

            byte[] keyBytes = new byte[16];
            System.arraycopy(hash, 0, keyBytes, 0, 16);

            return new SecretKeySpec(keyBytes, ALGORITHM);
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("Failed to generate encryption key", e);
        }
    }

    /**
     * Encrypts the given plaintext
     */
    public static String encrypt(String plainText) {
        try {
            SecretKey key = generateKey();
            Cipher cipher = Cipher.getInstance(TRANSFORMATION);
            cipher.init(Cipher.ENCRYPT_MODE, key);

            byte[] encryptedBytes = cipher.doFinal(plainText.getBytes(CHARSET));
            return Base64.getEncoder().encodeToString(encryptedBytes);
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("Failed to encrypt data", e);
        }
    }

    /**
     * Decrypts the given encrypted text
     */
    public static String decrypt(String encryptedText) {
        try {
            SecretKey key = generateKey();
            Cipher cipher = Cipher.getInstance(TRANSFORMATION);
            cipher.init(Cipher.DECRYPT_MODE, key);

            byte[] decryptedBytes = cipher.doFinal(Base64.getDecoder().decode(encryptedText));
            return new String(decryptedBytes, CHARSET);
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("Failed to decrypt data", e);
        }
    }
}