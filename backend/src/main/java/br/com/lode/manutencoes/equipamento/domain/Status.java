package br.com.lode.manutencoes.equipamento.domain;

public enum Status {

	OPERACIONAL("Operacional"),
	MANUTENCAO_NECESSARIA("Manutenção Necessária"),
	CRITICO("Crítico");

	private final String exibicao;

	Status(String exibicao) {
		this.exibicao = exibicao;
	}

	public String getExibicao() {
		return exibicao;
	}

}
