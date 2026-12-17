package br.com.lode.manutencoes.equipamento.domain;

public enum Tipo {

	BOMBA("Bomba"),
	PAINEL("Painel"),
	TUBULACAO("Tubulação");

	private final String exibicao;

	Tipo(String exibicao) {
		this.exibicao = exibicao;
	}

	public String getExibicao() {
		return exibicao;
	}

}
