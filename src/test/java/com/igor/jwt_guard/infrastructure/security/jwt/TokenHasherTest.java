package com.igor.jwt_guard.infrastructure.security.jwt;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TokenHasherTest {

    @Test
    @DisplayName("Should generate the SHA-256 hash in hexadecimal")
    void shouldGenerateSha256Hash() {
        assertEquals(
                "ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad",
                TokenHasher.hash("abc"));
    }

    @Test
    @DisplayName("Should generate the same hash for the same token")
    void shouldBeDeterministic() {
        assertEquals(TokenHasher.hash("token"), TokenHasher.hash("token"));
    }

    @Test
    @DisplayName("Should generate different hashes for different tokens")
    void shouldDifferForDifferentTokens() {
        assertNotEquals(TokenHasher.hash("token-a"), TokenHasher.hash("token-b"));
    }
}