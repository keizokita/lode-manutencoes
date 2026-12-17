package br.com.lode.manutencoes.equipamento.domain;

public enum Tipo {

	BOMBA("Bomba"),
	PAINEL("Painel"),
	TUBULACAO("Tubulação"),
	RESERVATORIO("Reservatório"),
	VALVULA("Válvula"),
	FILTRO("Filtro"),
	HIDROMETRO("Hidrômetro"),
	SENSOR_NIVEL("Sensor de Nível");

	private final String exibicao;

	Tipo(String exibicao) {
		this.exibicao = exibicao;
	}

	public String getExibicao() {
		return exibicao;
	}

}
