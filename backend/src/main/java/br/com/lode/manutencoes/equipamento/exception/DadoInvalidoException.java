package br.com.lode.manutencoes.equipamento.exception;

/** Dado de entrada recusado pela entidade (RN-01 a RN-05). */
public class DadoInvalidoException extends RuntimeException {

	private final String campo;

	public DadoInvalidoException(String campo, String mensagem) {
		super(mensagem);
		this.campo = campo;
	}

	public String getCampo() {
		return campo;
	}

}
