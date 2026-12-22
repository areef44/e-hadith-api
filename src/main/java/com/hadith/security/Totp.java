package com.hadith.security;

import java.net.URLEncoder;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Instant;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

public final class Totp {
    
    private static final String ALPHABET = "ABCDEFGHIJKLMNOPQRSTUVWXYZ234567";

    private static final SecureRandom RANDOM = new SecureRandom();

    private Totp(){
    }

    public static byte[] newSecret(){
        byte[] b = new byte[20];
        RANDOM.nextBytes(b);
        return b;
    }

    public static String base32(byte[] data) {
        StringBuilder sb = new StringBuilder();
        int buffer = 0;
        int bits = 0;
        for(byte b : data){
            buffer = (buffer << 8) | (b & 0xFF);
            bits += 8;
            while (bits >= 5) {
                sb.append(ALPHABET.charAt((buffer >> (bits - 5)) & 31));
                bits -= 5;
            }
        }
        if(bits > 0) {
            sb.append(ALPHABET.charAt((buffer >> (bits - 5)) & 31));
        }
        return sb.toString();
    }

    public static String uri(String issuer, String email, byte[] secret){
        String label = URLEncoder.encode(issuer + ":" +email, StandardCharsets.UTF_8).replace("+", "%20");
        String iss = URLEncoder.encode(issuer, StandardCharsets.UTF_8).replace("+", "%20");
        return "otpauth://totp/" + label + "?secret=" + base32(secret) + "&issuer" + iss + "&algorithm=SHA1&digits=6&period=30";
    }

    private static String code(byte[] secret, long step){
        try {
            byte[] msg = ByteBuffer.allocate(8).putLong(step).array();
            Mac mac = Mac.getInstance("HmacSHA1");
            mac.init(new SecretKeySpec(secret, "HmacSHA1"));
            byte[] h = mac.doFinal(msg);
            int off = h[h.length - 1] & 0x0F;
            int bin = ((h[off] & 0x7F) << 24) | ((h[off + 1] & 0xFF) << 16) | ((h[off + 2] & 0xFF) << 8) | (h[off + 3] & 0xFF);
            return String.format("%06d", bin % 1_000_000);
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }

    public static long verify(byte[] secret, String input, long lastUsedStep) {
        long now = Instant.now().getEpochSecond() / 30;
        byte[] in = input.getBytes(StandardCharsets.UTF_8);
        long matched = -1;
        for (long s = now - 1; s <= now + 1; s++){
            boolean eq = MessageDigest.isEqual(code(secret, s). getBytes(StandardCharsets.UTF_8), in);
            if(eq && s > lastUsedStep) {
                matched = s;
            }
        }
        return matched;
    }
}
