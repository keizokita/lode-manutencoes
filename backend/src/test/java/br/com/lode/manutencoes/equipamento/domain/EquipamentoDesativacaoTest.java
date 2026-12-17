package br.com.lode.manutencoes.equipamento.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

import java.time.LocalDate;

import br.com.lode.manutencoes.equipamento.exception.RegraNegocioException;
import org.assertj.core.api.ThrowableAssert.ThrowingCallable;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("T-08 — Desativação mantém o registro e bloqueia alterações")
class EquipamentoDesativacaoTest {

	private static final LocalDate DATA = LocalDate.of(2024, 3, 15);

	private Equipamento equipamento;

	@BeforeEach
	void desativarEquipamentoCritico() {
		equipamento = new Equipamento("Bomba 1", Tipo.BOMBA, DATA, Status.CRITICO);
		equipamento.desativar();
	}

	@Test
	@DisplayName("CA-01.13 — desativar muda só o campo ativo e mantém o status")
	void deveDesativarMantendoOStatus() {
		assertThat(equipamento.isAtivo()).isFalse();
		assertThat(equipamento.getStatus()).isEqualTo(Status.CRITICO);
	}

	@Test
	@DisplayName("CA-01.14 — equipamento desativado não pode ser editado")
	void naoDeveEditarDesativado() {
		deveSerRecusado(() -> equipamento.editar("Outro nome", Tipo.PAINEL, DATA));
	}

	@Test
	@DisplayName("CA-01.14 — equipamento desativado não pode ter o status alterado")
	void naoDeveAlterarStatusDeDesativado() {
		deveSerRecusado(() -> equipamento.alterarStatus(Status.OPERACIONAL));
	}

	@Test
	@DisplayName("CA-01.14 — equipamento desativado não pode ser desativado de novo")
	void naoDeveDesativarDeNovo() {
		deveSerRecusado(() -> equipamento.desativar());
	}

	private void deveSerRecusado(ThrowingCallable tentativa) {
		assertThatExceptionOfType(RegraNegocioException.class).isThrownBy(tentativa)
			.withMessage("Equipamento desativado não pode ser alterado");
		assertThat(equipamento.getNome()).isEqualTo("Bomba 1");
		assertThat(equipamento.getTipo()).isEqualTo(Tipo.BOMBA);
		assertThat(equipamento.getStatus()).isEqualTo(Status.CRITICO);
		assertThat(equipamento.isAtivo()).isFalse();
	}

}
