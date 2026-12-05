package com.example.transporte.vehicular.api_transporte.config.util;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.Arrays;
import java.util.Base64;

// Cifrado simétrico (no hash) del secreto TOTP: a diferencia de la contraseña,
// acá necesitamos poder leer el valor original para compararlo contra el código del usuario.
@Component
public class TotpEncryptionUtil {

    private static final String ALGORITMO = "AES/GCM/NoPadding";
    private static final int TAMANO_TAG_BITS = 128;
    private static final int TAMANO_IV_BYTES = 12;

    private final SecretKeySpec claveSecreta;
    private final SecureRandom secureRandom = new SecureRandom();

    public TotpEncryptionUtil(@Value("${app.totp.encryption-key}") String claveBase64) {
        byte[] claveBytes = Base64.getDecoder().decode(claveBase64);
        this.claveSecreta = new SecretKeySpec(claveBytes, "AES");
    }

    public String encrypt(String textoPlano) {
        try {
            byte[] iv = new byte[TAMANO_IV_BYTES];
            secureRandom.nextBytes(iv);
            Cipher cipher = Cipher.getInstance(ALGORITMO);
            cipher.init(Cipher.ENCRYPT_MODE, claveSecreta, new GCMParameterSpec(TAMANO_TAG_BITS, iv));
            byte[] cifrado = cipher.doFinal(textoPlano.getBytes(StandardCharsets.UTF_8));
            byte[] resultado = new byte[iv.length + cifrado.length];
            System.arraycopy(iv, 0, resultado, 0, iv.length);
            System.arraycopy(cifrado, 0, resultado, iv.length, cifrado.length);
            return Base64.getEncoder().encodeToString(resultado);
        } catch (Exception e) {
            throw new IllegalStateException("No se pudo cifrar el secreto 2FA", e);
        }
    }

    public String decrypt(String textoCifradoBase64) {
        try {
            byte[] datos = Base64.getDecoder().decode(textoCifradoBase64);
            byte[] iv = Arrays.copyOfRange(datos, 0, TAMANO_IV_BYTES);
            byte[] cifrado = Arrays.copyOfRange(datos, TAMANO_IV_BYTES, datos.length);
            Cipher cipher = Cipher.getInstance(ALGORITMO);
            cipher.init(Cipher.DECRYPT_MODE, claveSecreta, new GCMParameterSpec(TAMANO_TAG_BITS, iv));
            return new String(cipher.doFinal(cifrado), StandardCharsets.UTF_8);
        } catch (Exception e) {
            throw new IllegalStateException("No se pudo descifrar el secreto 2FA", e);
        }
    }
}