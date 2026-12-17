package br.com.lode.manutencoes.equipamento.exception;

/** Id inexistente (SPEC-02, 404). */
public class EquipamentoNaoEncontradoException extends RuntimeException {

	public EquipamentoNaoEncontradoException() {
		super("Equipamento não encontrado");
	}

}
