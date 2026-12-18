package com.etherware.springboot.util;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.spec.InvalidKeySpecException;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/**
 * Genera y verifica contraseñas con PBKDF2-HMAC-SHA256, sal aleatoria y múltiples iteraciones.
 */
public final class HashPassword {

    private static final String ALGORITMO = "PBKDF2WithHmacSHA256";
    private static final String PREFIJO = "pbkdf2_sha256";
    private static final int ITERACIONES = 120_000;
    private static final int LONGITUD_CLAVE_BITS = 256;
    private static final int LONGITUD_SAL_BYTES = 16;
    private static final SecureRandom ALEATORIO = new SecureRandom();

    private HashPassword() {
        // Clase utilitaria.
    }

    /**
     * Genera un hash seguro con formato pbkdf2_sha256$iteraciones$sal$hash.
     */
    public static String hashear(String contrasena) {
        if (contrasena == null || contrasena.isEmpty()) {
            throw new IllegalArgumentException("La contraseña no puede estar vacía.");
        }
        byte[] sal = new byte[LONGITUD_SAL_BYTES];
        ALEATORIO.nextBytes(sal);
        byte[] hash = derivar(contrasena.toCharArray(), sal, ITERACIONES, LONGITUD_CLAVE_BITS);
        Base64.Encoder base64 = Base64.getEncoder();
        return PREFIJO + "$" + ITERACIONES + "$" + base64.encodeToString(sal)
                + "$" + base64.encodeToString(hash);
    }

    /**
     * Compara una contraseña en texto plano con un hash almacenado en tiempo constante.
     */
    public static boolean verificar(String contrasena, String hashAlmacenado) {
        if (contrasena == null || hashAlmacenado == null) {
            return false;
        }
        String[] partes = hashAlmacenado.split("\\$");
        if (partes.length != 4 || !PREFIJO.equals(partes[0])) {
            return false;
        }
        try {
            int iteraciones = Integer.parseInt(partes[1]);
            byte[] sal = Base64.getDecoder().decode(partes[2]);
            byte[] esperado = Base64.getDecoder().decode(partes[3]);
            byte[] calculado = derivar(
                    contrasena.toCharArray(), sal, iteraciones, esperado.length * 8);
            return MessageDigest.isEqual(esperado, calculado);
        } catch (IllegalArgumentException ex) {
            return false;
        }
    }

    private static byte[] derivar(char[] contrasena, byte[] sal, int iteraciones, int bits) {
        PBEKeySpec especificacion = new PBEKeySpec(contrasena, sal, iteraciones, bits);
        try {
            SecretKeyFactory fabrica = SecretKeyFactory.getInstance(ALGORITMO);
            return fabrica.generateSecret(especificacion).getEncoded();
        } catch (NoSuchAlgorithmException | InvalidKeySpecException ex) {
            throw new IllegalStateException("No se pudo procesar la contraseña.", ex);
        } finally {
            especificacion.clearPassword();
        }
    }
}
