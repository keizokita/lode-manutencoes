package br.com.lode.manutencoes.equipamento.domain;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("T-05 — Edição não altera o status")
class EquipamentoEdicaoTest {

	@Test
	@DisplayName("CA-01.8 — editar nome, tipo e data mantém o status")
	void deveManterStatusAoEditar() {
		Equipamento equipamento = new Equipamento("Bomba 1", Tipo.BOMBA, LocalDate.of(2024, 3, 15),
				Status.MANUTENCAO_NECESSARIA);

		equipamento.editar("Painel 1", Tipo.PAINEL, LocalDate.of(2025, 1, 10));

		assertThat(equipamento.getNome()).isEqualTo("Painel 1");
		assertThat(equipamento.getTipo()).isEqualTo(Tipo.PAINEL);
		assertThat(equipamento.getDataInstalacao()).isEqualTo(LocalDate.of(2025, 1, 10));
		assertThat(equipamento.getStatus()).isEqualTo(Status.MANUTENCAO_NECESSARIA);
	}

}
