package br.com.lode.manutencoes.equipamento.exception;

/** Nome já usado por outro equipamento ativo (RN-10, RN-11). */
public class NomeEmUsoException extends RuntimeException {

	public static final String MENSAGEM = "Já existe um equipamento ativo com este nome";

	public NomeEmUsoException() {
		super(MENSAGEM);
	}

}
