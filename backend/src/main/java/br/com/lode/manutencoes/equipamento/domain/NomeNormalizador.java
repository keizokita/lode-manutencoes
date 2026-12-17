package br.com.lode.manutencoes.equipamento.domain;

import java.text.Normalizer;
import java.util.Locale;

/** Forma do nome usada só para comparar: sem espaços nas pontas, minúsculas e sem acentos (RN-10, ADR-0005). */
public final class NomeNormalizador {

	private NomeNormalizador() {
	}

	public static String normalizar(String nome) {
		String decomposto = Normalizer.normalize(nome.strip().toLowerCase(Locale.ROOT), Normalizer.Form.NFD);
		String semAcentos = decomposto.replaceAll("\\p{M}", "");
		// Recompõe o que a NFD separou e não é acento (ex.: hangul), para o texto não passar de 100 caracteres.
		return Normalizer.normalize(semAcentos, Normalizer.Form.NFC);
	}

}
