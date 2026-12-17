package br.com.lode.manutencoes.equipamento.domain;

import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

import java.time.LocalDate;

import br.com.lode.manutencoes.equipamento.exception.DadoInvalidoException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

@DisplayName("T-01 — Não cadastra sem nome")
class EquipamentoCadastroTest {

	@ParameterizedTest(name = "nome = [{0}]")
	@NullSource
	@ValueSource(strings = { "", "   " })
	@DisplayName("CA-01.1 — recusa cadastro sem nome")
	void naoDeveCadastrarSemNome(String nomeAusente) {
		LocalDate dataInstalacao = LocalDate.of(2024, 3, 15);

		assertThatExceptionOfType(DadoInvalidoException.class)
			.isThrownBy(() -> new Equipamento(nomeAusente, Tipo.BOMBA, dataInstalacao, Status.OPERACIONAL))
			.withMessage("O nome é obrigatório");
	}

}
