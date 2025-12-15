package com.community.security;

import java.io.InputStream;
import java.util.Properties;
import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.DESKeySpec;

public class EncryptionUtil {
    private static final String ALGORITHM = "DES";
    private static final String KEY = loadKey();
    
    private static String loadKey() {
        try (InputStream input = EncryptionUtil.class.getClassLoader().getResourceAsStream("environment.properties")) {
            Properties prop = new Properties();
            prop.load(input);
            return prop.getProperty("KEY");
        } catch (Exception e) {
            throw new RuntimeException("Failed to load encryption key", e);
        }
    }

    public static String encrypt(String data) throws Exception {
        DESKeySpec keySpec = new DESKeySpec(KEY.getBytes("UTF8"));
        SecretKeyFactory keyFactory = SecretKeyFactory.getInstance(ALGORITHM);
        SecretKey key = keyFactory.generateSecret(keySpec);

        Cipher cipher = Cipher.getInstance(ALGORITHM);
        cipher.init(Cipher.ENCRYPT_MODE, key);
        
        return new sun.misc.BASE64Encoder()
            .encode(cipher.doFinal(data.getBytes("UTF8")));
    }

    public static String decrypt(String encryptedData) throws Exception {
        DESKeySpec keySpec = new DESKeySpec(KEY.getBytes("UTF8"));
        SecretKeyFactory keyFactory = SecretKeyFactory.getInstance(ALGORITHM);
        SecretKey key = keyFactory.generateSecret(keySpec);

        Cipher cipher = Cipher.getInstance(ALGORITHM);
        cipher.init(Cipher.DECRYPT_MODE, key);
        
        byte[] decryptedBytes = cipher.doFinal(
            new sun.misc.BASE64Decoder().decodeBuffer(encryptedData)
        );
        return new String(decryptedBytes);
    }
}

