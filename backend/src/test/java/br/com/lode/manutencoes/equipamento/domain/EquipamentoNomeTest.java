package br.com.lode.manutencoes.equipamento.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

import java.time.LocalDate;

import br.com.lode.manutencoes.equipamento.exception.DadoInvalidoException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("RN-02 — O nome tem no máximo 100 caracteres")
class EquipamentoNomeTest {

	@Test
	@DisplayName("RN-02 — aceita 100 caracteres, sem contar os espaços das pontas")
	void deveAceitarNomeCom100Caracteres() {
		String nome = "a".repeat(100);

		assertThat(equipamentoCom("  " + nome + "  ").getNome()).isEqualTo(nome);
	}

	@Test
	@DisplayName("RN-02 — recusa 101 caracteres")
	void naoDeveAceitarNomeCom101Caracteres() {
		assertThatExceptionOfType(DadoInvalidoException.class).isThrownBy(() -> equipamentoCom("a".repeat(101)))
			.withMessage("O nome deve ter no máximo 100 caracteres");
	}

	private Equipamento equipamentoCom(String nome) {
		return new Equipamento(nome, Tipo.BOMBA, LocalDate.of(2024, 3, 15), Status.OPERACIONAL);
	}

}
