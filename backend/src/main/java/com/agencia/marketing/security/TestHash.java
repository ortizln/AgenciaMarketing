package com.agencia.marketing.security;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class TestHash {
    public static void main(String[] args) {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        String hash = encoder.encode("admin123");
        System.out.println("Generated hash: " + hash);
        
        // Test if hash matches
        boolean matches = encoder.matches("admin123", hash);
        System.out.println("Matches: " + matches);
    }
}
