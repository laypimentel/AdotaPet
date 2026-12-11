package controller;

import java.security.GeneralSecurityException;
import java.security.SecureRandom;
import java.util.Base64;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public class Criptografia {

	public static String gerarHash(String senha) {
		byte[] salt = new byte[16];
		new SecureRandom().nextBytes(salt);
		return montar(salt, calcular(senha, salt));
	}

	public static String gerarHash(String senha, String armazenada) {
		String[] partes = armazenada.split(":");
		byte[] salt = Base64.getDecoder().decode(partes[0]);
		return montar(salt, calcular(senha, salt));
	}

	private static String montar(byte[] salt, byte[] hash) {
		return Base64.getEncoder().encodeToString(salt) + ":" + Base64.getEncoder().encodeToString(hash);
	}

	private static byte[] calcular(String senha, byte[] salt) {
		try {
			PBEKeySpec spec = new PBEKeySpec(senha.toCharArray(), salt, 210000, 256);
			SecretKeyFactory fabrica = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
			return fabrica.generateSecret(spec).getEncoded();
		} catch (GeneralSecurityException e) {
			throw new IllegalStateException("Erro ao processar a senha.");
		}
	}
}
