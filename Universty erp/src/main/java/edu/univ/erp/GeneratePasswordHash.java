package edu.univ.erp;

import edu.univ.erp.auth.password_hasher;


public class GeneratePasswordHash {
    public static void main(String[] args) {
        String password = "admin123";
        String hash = password_hasher.hash(password);
        System.out.println("Password: " + password);
        System.out.println("Hash: " + hash);
        
        
        boolean matches = password_hasher.verify(password, hash);
        System.out.println("Verification: " + matches);
    }
}


