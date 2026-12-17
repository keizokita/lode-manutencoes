package br.com.lode.manutencoes.equipamento.exception;

/** Operação recusada por uma regra de negócio (RN-07, RN-09, RN-11). */
public class RegraNegocioException extends RuntimeException {

	public RegraNegocioException(String mensagem) {
		super(mensagem);
	}

}
