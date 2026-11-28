package com.sisano.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;

public class SecurityUtil {

    private static final SecureRandom random = new SecureRandom();

    // Encripta cualquier texto con SHA-256 (devuelve 64 caracteres hexadecimales)
    public static String hashPassword(String plainText) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] encodedHash = digest.digest(plainText.getBytes(StandardCharsets.UTF_8));
            StringBuilder hexString = new StringBuilder();
            for (byte b : encodedHash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (Exception e) {
            throw new RuntimeException("Error al encriptar contraseña", e);
        }
    }

    // Genera un código numérico aleatorio de 6 dígitos para 2FA / recuperación
    public static String generarCodigo2FA() {
        int codigo = 100000 + random.nextInt(900000);
        return String.valueOf(codigo);
    }
}