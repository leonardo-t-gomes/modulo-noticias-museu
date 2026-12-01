package util;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.spec.InvalidKeySpecException;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public final class SenhaUtil {

    private static final int ITERACOES = 65536;
    private static final int TAMANHO_CHAVE = 256;
    private static final String ALGORITMO = "PBKDF2WithHmacSHA256";

    private SenhaUtil() {
    }

    public static String gerarHash(String senhaPura) {
        try {
            byte[] salt = new byte[16];
            new SecureRandom().nextBytes(salt);
            byte[] hash = pbkdf2(senhaPura.toCharArray(), salt);
            return Base64.getEncoder().encodeToString(salt) + ":" + Base64.getEncoder().encodeToString(hash);
        } catch (Exception e) {
            throw new RuntimeException("Erro ao gerar hash da senha.", e);
        }
    }

    public static boolean verificarSenha(String senhaDigitada, String hashArmazenado) {
        if (senhaDigitada == null || hashArmazenado == null || hashArmazenado.isEmpty()) {
            return false;
        }
        if (!hashArmazenado.contains(":")) {
            return MessageDigest.isEqual(
                    senhaDigitada.getBytes(java.nio.charset.StandardCharsets.UTF_8),
                    hashArmazenado.getBytes(java.nio.charset.StandardCharsets.UTF_8)
            );
        }
        try {
            String[] partes = hashArmazenado.split(":", 2);
            byte[] salt = Base64.getDecoder().decode(partes[0]);
            byte[] hashOriginal = Base64.getDecoder().decode(partes[1]);
            byte[] hashTentativa = pbkdf2(senhaDigitada.toCharArray(), salt);
            return MessageDigest.isEqual(hashOriginal, hashTentativa);
        } catch (Exception e) {
            return false;
        }
    }

    private static byte[] pbkdf2(char[] senha, byte[] salt)
            throws NoSuchAlgorithmException, InvalidKeySpecException {
        PBEKeySpec spec = new PBEKeySpec(senha, salt, ITERACOES, TAMANHO_CHAVE);
        SecretKeyFactory skf = SecretKeyFactory.getInstance(ALGORITMO);
        return skf.generateSecret(spec).getEncoded();
    }
}