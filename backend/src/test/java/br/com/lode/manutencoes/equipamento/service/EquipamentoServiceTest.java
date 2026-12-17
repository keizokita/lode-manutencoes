package br.com.lode.manutencoes.equipamento.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.mockito.AdditionalAnswers.returnsFirstArg;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.EnumSet;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;

import br.com.lode.manutencoes.equipamento.domain.Equipamento;
import br.com.lode.manutencoes.equipamento.domain.Status;
import br.com.lode.manutencoes.equipamento.domain.Tipo;
import br.com.lode.manutencoes.equipamento.dto.EquipamentoCadastroRequest;
import br.com.lode.manutencoes.equipamento.dto.EquipamentoEdicaoRequest;
import br.com.lode.manutencoes.equipamento.dto.EquipamentoResponse;
import br.com.lode.manutencoes.equipamento.exception.EquipamentoNaoEncontradoException;
import br.com.lode.manutencoes.equipamento.exception.NomeEmUsoException;
import br.com.lode.manutencoes.equipamento.repository.EquipamentoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Named;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class EquipamentoServiceTest {

	private static final LocalDate DATA = LocalDate.of(2024, 3, 15);

	private static final String NOME_EM_USO = "Já existe um equipamento ativo com este nome";

	@Mock
	private EquipamentoRepository repository;

	@InjectMocks
	private EquipamentoService service;

	@BeforeEach
	void salvarDevolveOProprioEquipamento() {
		lenient().when(repository.save(any())).then(returnsFirstArg());
	}

	@Nested
	@DisplayName("T-03 — Cadastro válido é salvo ativo")
	class Cadastro {

		@Test
		@DisplayName("CA-01.2 — salva o cadastro válido como ativo")
		void deveSalvarCadastroValidoComoAtivo() {
			EquipamentoResponse salvo = service
				.cadastrar(new EquipamentoCadastroRequest(" Bomba 1 ", Tipo.BOMBA, DATA, Status.CRITICO));

			assertThat(salvo).isEqualTo(new EquipamentoResponse(null, "Bomba 1", Tipo.BOMBA, DATA, Status.CRITICO, true));
			verify(repository).save(any(Equipamento.class));
		}

		@Test
		@DisplayName("CA-01.9 — cadastro sem status vira Operacional")
		void deveAssumirOperacionalQuandoStatusNaoForInformado() {
			EquipamentoResponse salvo = service
				.cadastrar(new EquipamentoCadastroRequest("Bomba 1", Tipo.BOMBA, DATA, null));

			assertThat(salvo.status()).isEqualTo(Status.OPERACIONAL);
		}

	}

	@Nested
	@DisplayName("T-06 — Equipamento inexistente gera \"não encontrado\"")
	class Inexistente {

		static List<Named<Consumer<EquipamentoService>>> operacoesPorId() {
			return List.of(Named.of("RF-02 buscar", s -> s.buscarPorId(99L)),
					Named.of("RF-04 editar",
							s -> s.editar(99L, new EquipamentoEdicaoRequest("Bomba 1", Tipo.BOMBA, DATA))),
					Named.of("RF-05 alterar status", s -> s.alterarStatus(99L, Status.CRITICO)),
					Named.of("RF-06 desativar", s -> s.desativar(99L)),
					Named.of("RF-17 reativar", s -> s.reativar(99L)));
		}

		@ParameterizedTest(name = "{0}")
		@MethodSource("operacoesPorId")
		@DisplayName("CA-02.3 — id inexistente não é encontrado")
		void deveRecusarIdInexistente(Consumer<EquipamentoService> operacao) {
			when(repository.findById(99L)).thenReturn(Optional.empty());

			assertThatExceptionOfType(EquipamentoNaoEncontradoException.class)
				.isThrownBy(() -> operacao.accept(service))
				.withMessage("Equipamento não encontrado");
			verify(repository, never()).save(any());
		}

	}

	@Nested
	@DisplayName("T-07 — Nome único entre ativos")
	class NomeUnico {

		@Test
		@DisplayName("CA-01.10 — recusa nome já usado por ativo, ignorando maiúsculas, acentos e espaços nas pontas")
		void naoDeveCadastrarNomeRepetidoEntreAtivos() {
			when(repository.existsByNomeNormalizadoAndAtivoTrue("bomba 1")).thenReturn(true);

			assertThatExceptionOfType(NomeEmUsoException.class)
				.isThrownBy(() -> service
					.cadastrar(new EquipamentoCadastroRequest(" BÓMBA 1 ", Tipo.BOMBA, DATA, null)))
				.withMessage(NOME_EM_USO);
			verify(repository, never()).save(any());
		}

		@Test
		@DisplayName("CA-01.11 — aceita nome igual ao de um desativado, porque só os ativos são consultados")
		void deveCadastrarNomeIgualAoDeDesativado() {
			when(repository.existsByNomeNormalizadoAndAtivoTrue("bomba 1")).thenReturn(false);

			EquipamentoResponse salvo = service
				.cadastrar(new EquipamentoCadastroRequest("Bomba 1", Tipo.BOMBA, DATA, null));

			assertThat(salvo.nome()).isEqualTo("Bomba 1");
		}

		@Test
		@DisplayName("CA-01.12 — aceita a edição que mantém o próprio nome, porque o próprio id fica fora da consulta")
		void deveEditarMantendoOProprioNome() {
			when(repository.findById(1L)).thenReturn(Optional.of(equipamento()));
			when(repository.existsByNomeNormalizadoAndAtivoTrueAndIdNot("bomba 1", 1L)).thenReturn(false);

			EquipamentoResponse editado = service.editar(1L, new EquipamentoEdicaoRequest("Bomba 1", Tipo.PAINEL, DATA));

			assertThat(editado.nome()).isEqualTo("Bomba 1");
			assertThat(editado.tipo()).isEqualTo(Tipo.PAINEL);
		}

		@Test
		@DisplayName("CA-01.10 — recusa a edição para o nome de outro ativo")
		void naoDeveEditarParaNomeDeOutroAtivo() {
			Equipamento equipamento = equipamento();
			when(repository.findById(1L)).thenReturn(Optional.of(equipamento));
			when(repository.existsByNomeNormalizadoAndAtivoTrueAndIdNot("bomba 2", 1L)).thenReturn(true);

			assertThatExceptionOfType(NomeEmUsoException.class)
				.isThrownBy(() -> service.editar(1L, new EquipamentoEdicaoRequest("Bomba 2", Tipo.BOMBA, DATA)))
				.withMessage(NOME_EM_USO);
			assertThat(equipamento.getNome()).isEqualTo("Bomba 1");
		}

	}

	@Nested
	@DisplayName("T-08 — Consulta de desativados")
	class ConsultaDeDesativados {

		@Test
		@DisplayName("CA-01.18 — a consulta de desativados traz só os desativados")
		void deveListarSoOsDesativados() {
			Equipamento desativado = equipamento();
			desativado.desativar();
			when(repository.findByAtivoAndNomeNormalizadoContainingAndStatusInOrderByNomeNormalizadoAscIdAsc(false, "",
					EnumSet.allOf(Status.class)))
				.thenReturn(List.of(desativado));

			List<EquipamentoResponse> lista = service.listar(false, "", null);

			assertThat(lista).singleElement().extracting(EquipamentoResponse::ativo).isEqualTo(false);
		}

	}

	@Nested
	@DisplayName("T-09 — Reativação com nome em uso")
	class Reativacao {

		@Test
		@DisplayName("CA-01.16 — recusa a reativação se outro ativo tiver o mesmo nome")
		void naoDeveReativarComNomeEmUso() {
			Equipamento desativado = equipamento();
			desativado.desativar();
			when(repository.findById(1L)).thenReturn(Optional.of(desativado));
			when(repository.existsByNomeNormalizadoAndAtivoTrue("bomba 1")).thenReturn(true);

			assertThatExceptionOfType(NomeEmUsoException.class).isThrownBy(() -> service.reativar(1L))
				.withMessage(NOME_EM_USO);
			assertThat(desativado.isAtivo()).isFalse();
		}

	}

	private static Equipamento equipamento() {
		return new Equipamento("Bomba 1", Tipo.BOMBA, DATA, Status.OPERACIONAL);
	}

}
