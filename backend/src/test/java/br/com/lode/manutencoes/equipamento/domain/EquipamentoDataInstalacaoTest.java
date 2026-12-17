package br.com.lode.manutencoes.equipamento.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

import java.time.LocalDate;

import br.com.lode.manutencoes.equipamento.exception.DadoInvalidoException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("T-04 — Data de instalação futura é recusada")
class EquipamentoDataInstalacaoTest {

	@Test
	@DisplayName("CA-01.4 — recusa data de instalação no futuro")
	void naoDeveCadastrarComDataFutura() {
		LocalDate amanha = LocalDate.now().plusDays(1);

		assertThatExceptionOfType(DadoInvalidoException.class)
			.isThrownBy(() -> new Equipamento("Bomba 1", Tipo.BOMBA, amanha, Status.OPERACIONAL))
			.withMessage("A data de instalação não pode estar no futuro");
	}

	@Test
	@DisplayName("CA-01.4 — aceita a data de hoje (caso de borda)")
	void deveCadastrarComDataDeHoje() {
		LocalDate hoje = LocalDate.now();

		Equipamento equipamento = new Equipamento("Bomba 1", Tipo.BOMBA, hoje, Status.OPERACIONAL);

		assertThat(equipamento.getDataInstalacao()).isEqualTo(hoje);
	}

}
