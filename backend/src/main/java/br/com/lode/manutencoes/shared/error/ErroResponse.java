package br.com.lode.manutencoes.shared.error;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;

/** Formato de erro da SPEC-02. {@code campos} só aparece nos erros 400 de validação. */
public record ErroResponse(int status, String erro, String mensagem,
		@JsonInclude(JsonInclude.Include.NON_EMPTY) List<CampoInvalido> campos) {

	public record CampoInvalido(String campo, String mensagem) {
	}

}
