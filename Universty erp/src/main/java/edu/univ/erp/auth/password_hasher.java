package edu.univ.erp.auth;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.spec.InvalidKeySpecException;
import java.security.spec.KeySpec;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public class password_hasher {
    
    private static final String ALGORITHM = "PBKDF2WithHmacSHA256";
    private static final int ITERATIONS = 65536;
    private static final int KEY_LENGTH = 256;
    
    private static final SecureRandom random = new SecureRandom();
    private static final SecretKeyFactory keyFactory;
    
    static {
        try {
            keyFactory = SecretKeyFactory.getInstance(ALGORITHM);
        } catch (NoSuchAlgorithmException e1) {
            throw new RuntimeException("Failed to initialize password_hasher: " + e1.getMessage(), e1);
        }
    }
    
    public static String hash(String password) {
        if (password == null) {
            throw new IllegalArgumentException("Password cannot be null");
        }
        
        byte[] salt = new byte[16];
        random.nextBytes(salt);
        
        KeySpec spec = new PBEKeySpec(password.toCharArray(), salt, ITERATIONS, KEY_LENGTH);
        
        try {
            byte[] hash = keyFactory.generateSecret(spec).getEncoded();
            
            String encoded_salt = Base64.getEncoder().encodeToString(salt);
            String encoded_hash = Base64.getEncoder().encodeToString(hash);
            
            return ITERATIONS + ":" + encoded_salt + ":" + encoded_hash;
            
        } catch (InvalidKeySpecException e) {
            throw new RuntimeException("Error generating password hash", e);
        }
    }
    
    public static boolean verify(String password, String storedHash) {
        if (password == null || storedHash == null) {
            return false;
        }
        
        try {
            String[] parts = storedHash.split(":", 3);
            if (parts.length != 3) {
                return false;
            }
            
            int iterations = Integer.parseInt(parts[0]);
            byte[] salt = Base64.getDecoder().decode(parts[1]);
            byte[] expected_hash = Base64.getDecoder().decode(parts[2]);
            
            KeySpec spec = new PBEKeySpec(password.toCharArray(), salt, iterations, KEY_LENGTH);
            byte[] actual_hash = keyFactory.generateSecret(spec).getEncoded();
            
            return slowEquals(actual_hash, expected_hash);
            
        } catch (InvalidKeySpecException e) {
            return false;
        } catch (IllegalArgumentException e) {
            return false;
        }
    }
     
    private static boolean slowEquals(byte[] a, byte[] b) {
        if (a.length != b.length) {
            return false;
        }
        
        int result = 0;
        for (int i = 0; i < a.length; i++) {
            result |= a[i] ^ b[i];
        }
        
        return result == 0;
    }
     
    public static boolean isValidHashFormat(String hash) {
        try {
            String[] parts = hash.split(":", 3);
            return parts.length == 3 && 
                   parts[0].matches("\\d+") && 
                   Base64.getDecoder().decode(parts[1]) != null &&
                   Base64.getDecoder().decode(parts[2]) != null;
        } catch (IllegalArgumentException e) {
            return false;
        }
    }
}

