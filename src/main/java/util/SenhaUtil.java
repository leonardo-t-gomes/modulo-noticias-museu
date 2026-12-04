package util;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.spec.InvalidKeySpecException;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/*
 * Classe utilitária final responsável por gerar e validar hashes de senhas
 * usando PBKDF2 com HMAC-SHA256 e salt aleatório por senha. Ela nunca armazena
 * nem compara senhas em texto puro e utiliza comparação em tempo constante para
 * verificar credenciais com segurança.
 */
public final class SenhaUtil {

    private static final int ITERACOES = 65536;
    private static final int TAMANHO_CHAVE = 256;
    private static final String ALGORITMO = "PBKDF2WithHmacSHA256";

    // Construtor privado para impedir instanciação da classe utilitária
    private SenhaUtil() {
    }

    // Gera um salt aleatório de 16 bytes, calcula o hash PBKDF2 e retorna "saltBase64:hashBase64"
    public static String gerarHash(String senhaPura) {
        if (senhaPura == null || senhaPura.isEmpty()) {
            throw new IllegalArgumentException("Senha não pode ser nula ou vazia.");
        }
        try {
            // Gera um salt único por senha para evitar hashes idênticos e ataques de tabela pré-computada
            byte[] salt = new byte[16];
            new SecureRandom().nextBytes(salt);
            byte[] hash = pbkdf2(senhaPura.toCharArray(), salt);
            return Base64.getEncoder().encodeToString(salt) + ":" + Base64.getEncoder().encodeToString(hash);
        } catch (Exception e) {
            throw new RuntimeException("Erro ao gerar hash da senha.", e);
        }
    }

    // Recalcula o hash da senha digitada com o salt salvo e compara em tempo constante
    public static boolean verificarSenha(String senhaDigitada, String hashArmazenado) {
        if (senhaDigitada == null || hashArmazenado == null || !hashArmazenado.contains(":")) {
            return false;
        }
        try {
            // Separa o salt e o hash original armazenados no formato "salt:hash"
            String[] partes = hashArmazenado.split(":", 2);
            byte[] salt = Base64.getDecoder().decode(partes[0]);
            byte[] hashOriginal = Base64.getDecoder().decode(partes[1]);
            byte[] hashTentativa = pbkdf2(senhaDigitada.toCharArray(), salt);

            // MessageDigest.isEqual reduz risco de timing attack ao comparar arrays de bytes
            return MessageDigest.isEqual(hashOriginal, hashTentativa);
        } catch (Exception e) {
            return false;
        }
    }

    // Executa a derivação de chave PBKDF2 com os parâmetros configurados
    private static byte[] pbkdf2(char[] senha, byte[] salt)
            throws NoSuchAlgorithmException, InvalidKeySpecException {
        PBEKeySpec spec = new PBEKeySpec(senha, salt, ITERACOES, TAMANHO_CHAVE);
        SecretKeyFactory skf = SecretKeyFactory.getInstance(ALGORITMO);
        return skf.generateSecret(spec).getEncoded();
    }
}