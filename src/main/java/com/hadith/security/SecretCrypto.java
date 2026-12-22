package com.hadith.security;

import java.security.SecureRandom;
import java.util.Base64;

import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class SecretCrypto {
    
    private final SecretKeySpec key;
    private final SecureRandom random = new SecureRandom();

    public SecretCrypto(@Value("${app.totp.encryption-key}") String base64Key){
        byte[] k = Base64.getDecoder().decode(base64Key);
        if(k.length !=32) {
            throw new IllegalStateException("app.totp.encryption-key harus 32 byte(base64)");
        }
        this.key = new SecretKeySpec(k, "AES");
    }

    public String encrypt(byte[] plain){
        try {
            byte[] iv = new byte[12];
            random.nextBytes(iv);
            Cipher c = Cipher.getInstance("AES/GCM/NoPadding");
            c.init(Cipher.ENCRYPT_MODE, key, new GCMParameterSpec(128, iv));
            byte[] ct = c.doFinal(plain);
            byte[] out = new byte[iv.length + ct.length];
            System.arraycopy(iv, 0, out, 0, iv.length);
            System.arraycopy(ct, 0, out, iv.length, ct.length);
            return Base64.getEncoder().encodeToString(out);
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }

    public byte[] decrypt(String base64){
        try {
            byte[] in = Base64.getDecoder().decode(base64);
            Cipher c = Cipher.getInstance("AES/GCM/NoPadding");
            c.init(Cipher.DECRYPT_MODE, key, new GCMParameterSpec(128, in, 0, 12));
            return c.doFinal(in, 12, in.length - 12);
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }
}
