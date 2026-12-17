package br.com.lode.manutencoes.equipamento.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

import java.time.LocalDate;

import br.com.lode.manutencoes.equipamento.exception.RegraNegocioException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("T-09 — Reativação volta a ativo com o status de antes")
class EquipamentoReativacaoTest {

	@Test
	@DisplayName("CA-01.15 — reativar volta a ativo e mantém o status de antes")
	void deveReativarComOStatusDeAntes() {
		Equipamento equipamento = equipamentoCritico();
		equipamento.desativar();

		equipamento.reativar();

		assertThat(equipamento.isAtivo()).isTrue();
		assertThat(equipamento.getStatus()).isEqualTo(Status.CRITICO);
	}

	@Test
	@DisplayName("CA-01.17 — recusa a reativação de equipamento já ativo")
	void naoDeveReativarEquipamentoAtivo() {
		Equipamento equipamento = equipamentoCritico();

		assertThatExceptionOfType(RegraNegocioException.class).isThrownBy(equipamento::reativar)
			.withMessage("O equipamento já está ativo");
		assertThat(equipamento.isAtivo()).isTrue();
	}

	private Equipamento equipamentoCritico() {
		return new Equipamento("Bomba 1", Tipo.BOMBA, LocalDate.of(2024, 3, 15), Status.CRITICO);
	}

}
