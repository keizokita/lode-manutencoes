package br.com.lode.manutencoes.equipamento.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

import java.time.LocalDate;

import br.com.lode.manutencoes.equipamento.exception.DadoInvalidoException;
import br.com.lode.manutencoes.equipamento.exception.RegraNegocioException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("T-02 — Alteração de status funciona")
class EquipamentoStatusTest {

	@Test
	@DisplayName("CA-01.5 — altera o status quando o novo é diferente do atual")
	void deveAlterarStatusQuandoNovoStatusForDiferente() {
		Equipamento equipamento = equipamentoCom(Status.OPERACIONAL);

		equipamento.alterarStatus(Status.CRITICO);

		assertThat(equipamento.getStatus()).isEqualTo(Status.CRITICO);
	}

	@Test
	@DisplayName("CA-01.6 — recusa a troca para o mesmo status")
	void naoDeveAlterarParaOMesmoStatus() {
		Equipamento equipamento = equipamentoCom(Status.CRITICO);

		assertThatExceptionOfType(RegraNegocioException.class)
			.isThrownBy(() -> equipamento.alterarStatus(Status.CRITICO))
			.withMessage("O equipamento já está com este status");
		assertThat(equipamento.getStatus()).isEqualTo(Status.CRITICO);
	}

	@Test
	@DisplayName("CA-01.7 — recusa status nulo e mantém o atual")
	void naoDeveAlterarParaStatusNulo() {
		Equipamento equipamento = equipamentoCom(Status.OPERACIONAL);

		assertThatExceptionOfType(DadoInvalidoException.class).isThrownBy(() -> equipamento.alterarStatus(null))
			.withMessage("O status é obrigatório");
		assertThat(equipamento.getStatus()).isEqualTo(Status.OPERACIONAL);
	}

	@Test
	@DisplayName("CA-01.7 — recusa valor fora da lista e mantém o atual")
	void naoDeveAlterarParaValorForaDaLista() {
		Equipamento equipamento = equipamentoCom(Status.OPERACIONAL);

		assertThatExceptionOfType(IllegalArgumentException.class)
			.isThrownBy(() -> equipamento.alterarStatus(Status.valueOf("DESATIVADO")));
		assertThat(equipamento.getStatus()).isEqualTo(Status.OPERACIONAL);
	}

	private Equipamento equipamentoCom(Status status) {
		return new Equipamento("Bomba submersa", Tipo.BOMBA, LocalDate.of(2024, 3, 15), status);
	}

}
