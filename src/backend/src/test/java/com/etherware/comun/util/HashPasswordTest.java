package com.etherware.comun.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/**
 * Pruebas del almacenamiento seguro de contraseñas con PBKDF2.
 */
class HashPasswordTest {

    @Test
    void hashTieneFormatoEsperadoYVerificaCorrectamente() {
        String hash = HashPassword.hashear("Fresa2026");
        String[] partes = hash.split("\\$");
        assertEquals(4, partes.length);
        assertEquals("pbkdf2_sha256", partes[0]);
        assertEquals("120000", partes[1]);
        assertTrue(HashPassword.verificar("Fresa2026", hash));
        assertFalse(HashPassword.verificar("Fresa2027", hash));
    }

    @Test
    void cadaHashUsaSalDiferente() {
        String primero = HashPassword.hashear("Fresa2026");
        String segundo = HashPassword.hashear("Fresa2026");
        assertNotEquals(primero, segundo);
        assertTrue(HashPassword.verificar("Fresa2026", segundo));
    }

    @Test
    void hashesInvalidosNoAutentican() {
        assertFalse(HashPassword.verificar("Fresa2026", "texto-plano"));
        assertFalse(HashPassword.verificar("Fresa2026", "pbkdf2_sha256$120000$***$***"));
        assertFalse(HashPassword.verificar(null, HashPassword.hashear("Fresa2026")));
    }

    @Test
    void contrasenaVaciaNoGeneraHash() {
        assertThrows(IllegalArgumentException.class, () -> HashPassword.hashear(""));
    }
}
