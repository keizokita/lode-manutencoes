package br.com.lode.manutencoes.equipamento.api;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.empty;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;

import br.com.lode.manutencoes.equipamento.domain.Equipamento;
import br.com.lode.manutencoes.equipamento.domain.Status;
import br.com.lode.manutencoes.equipamento.domain.Tipo;
import br.com.lode.manutencoes.equipamento.repository.EquipamentoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

/** Usa o PostgreSQL de verdade. Sem Docker na máquina, é pulado e os demais testes continuam rodando. */
@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers(disabledWithoutDocker = true)
@DisplayName("T-10 — A API devolve os códigos e o formato de erro da SPEC-02")
class EquipamentoApiTest {

	private static final String URL = "/api/equipamentos";

	private static final String NOME_EM_USO = "Já existe um equipamento ativo com este nome";

	@Container
	@ServiceConnection
	static final PostgreSQLContainer BANCO = new PostgreSQLContainer("postgres:19");

	@Autowired
	private MockMvc mvc;

	@Autowired
	private EquipamentoRepository repository;

	@BeforeEach
	void limparBanco() {
		repository.deleteAll();
	}

	@Test
	@DisplayName("CA-02.1 — cadastro válido responde 201 com id e ativo, mesmo que ativo=false seja enviado")
	void deveCadastrar() throws Exception {
		enviar(post(URL), """
				{"nome": " Bomba 1 ", "tipo": "BOMBA", "dataInstalacao": "2024-03-15", "ativo": false}""")
			.andExpect(status().isCreated())
			.andExpect(jsonPath("$.id").isNumber())
			.andExpect(jsonPath("$.nome").value("Bomba 1"))
			.andExpect(jsonPath("$.tipo").value("BOMBA"))
			.andExpect(jsonPath("$.dataInstalacao").value("2024-03-15"))
			.andExpect(jsonPath("$.status").value("OPERACIONAL"))
			.andExpect(jsonPath("$.ativo").value(true))
			.andExpect(jsonPath("$.length()").value(6));
	}

	@Test
	@DisplayName("CA-02.2 — cadastro sem nome responde 400 no formato de erro comum")
	void naoDeveCadastrarSemNome() throws Exception {
		enviar(post(URL), """
				{"nome": "  ", "tipo": "BOMBA", "dataInstalacao": "2024-03-15"}""").andExpect(status().isBadRequest())
			.andExpect(content().json("""
					{
					  "status": 400,
					  "erro": "Dados inválidos",
					  "mensagem": "Um ou mais campos estão inválidos",
					  "campos": [{"campo": "nome", "mensagem": "O nome é obrigatório"}]
					}"""));
	}

	@ParameterizedTest(name = "tipo = {0}")
	@ValueSource(strings = { "\"MOTOR\"", "0" })
	@DisplayName("CA-01.3 — tipo fora da lista responde 400 e informa os valores aceitos")
	void naoDeveCadastrarTipoForaDaLista(String tipo) throws Exception {
		enviar(post(URL), """
				{"nome": "Bomba 1", "tipo": %s, "dataInstalacao": "2024-03-15"}""".formatted(tipo))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.campos[0].campo").value("tipo"))
			.andExpect(jsonPath("$.campos[0].mensagem")
				.value("Tipo inválido. Valores aceitos: BOMBA, PAINEL, TUBULACAO, "
						+ "RESERVATORIO, VALVULA, FILTRO, HIDROMETRO, SENSOR_NIVEL"));
	}

	@ParameterizedTest(name = "{0}")
	@EnumSource(Tipo.class)
	@DisplayName("CA-01.2 — todo tipo da lista é aceito pela API e pelo banco")
	void deveCadastrarTodosOsTipos(Tipo tipo) throws Exception {
		enviar(post(URL), """
				{"nome": "Equipamento", "tipo": "%s", "dataInstalacao": "2024-03-15"}""".formatted(tipo))
			.andExpect(status().isCreated())
			.andExpect(jsonPath("$.tipo").value(tipo.name()));
	}

	@Test
	@DisplayName("CA-02.3 — id inexistente responde 404 em todas as operações por id")
	void deveResponder404ParaIdInexistente() throws Exception {
		String url = URL + "/999999";

		naoEncontrado(mvc.perform(get(url)));
		naoEncontrado(enviar(put(url), edicao("Bomba 1")));
		naoEncontrado(enviar(patch(url + "/status"), """
				{"status": "CRITICO"}"""));
		naoEncontrado(mvc.perform(delete(url)));
		naoEncontrado(mvc.perform(patch(url + "/reativar")));
	}

	@Test
	@DisplayName("CA-02.4 — status igual ao atual responde 422 e não muda")
	void naoDeveAlterarParaOMesmoStatus() throws Exception {
		Long id = salvar("Bomba 1", Status.CRITICO, true);

		regraViolada(enviar(patch(URL + "/" + id + "/status"), """
				{"status": "CRITICO"}"""), "O equipamento já está com este status");
		mvc.perform(get(URL + "/" + id)).andExpect(jsonPath("$.status").value("CRITICO"));
	}

	@Test
	@DisplayName("CA-02.5 — status fora da lista responde 400")
	void naoDeveAlterarParaStatusForaDaLista() throws Exception {
		Long id = salvar("Bomba 1", Status.OPERACIONAL, true);

		enviar(patch(URL + "/" + id + "/status"), """
				{"status": "DESATIVADO"}""").andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.campos[0].mensagem")
				.value("Status inválido. Valores aceitos: OPERACIONAL, MANUTENCAO_NECESSARIA, CRITICO"));
	}

	@Test
	@DisplayName("CA-02.6 — status enviado na edição é ignorado")
	void deveIgnorarStatusNaEdicao() throws Exception {
		Long id = salvar("Bomba 1", Status.MANUTENCAO_NECESSARIA, true);

		enviar(put(URL + "/" + id), """
				{"nome": "Bomba 1A", "tipo": "PAINEL", "dataInstalacao": "2024-03-16", "status": "CRITICO"}""")
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.nome").value("Bomba 1A"))
			.andExpect(jsonPath("$.status").value("MANUTENCAO_NECESSARIA"));
	}

	@Test
	@DisplayName("CA-02.7 — nome já usado por ativo responde 409 no cadastro e na edição")
	void naoDeveRepetirNomeEntreAtivos() throws Exception {
		salvar("Bomba 1", Status.OPERACIONAL, true);
		Long outro = salvar("Bomba 2", Status.OPERACIONAL, true);

		conflito(enviar(post(URL), edicao("bómba 1")));
		conflito(enviar(put(URL + "/" + outro), edicao("BOMBA 1")));
		enviar(put(URL + "/" + outro), edicao("Bomba 2")).andExpect(status().isOk());
	}

	@Test
	@DisplayName("CA-02.8 — equipamento desativado sai da listagem padrão")
	void deveDesativarERetirarDaListagemPadrao() throws Exception {
		Long id = salvar("Bomba 1", Status.CRITICO, true);

		mvc.perform(delete(URL + "/" + id)).andExpect(status().isNoContent()).andExpect(content().string(""));

		mvc.perform(get(URL)).andExpect(status().isOk()).andExpect(jsonPath("$", empty()));
		mvc.perform(get(URL + "/" + id))
			.andExpect(jsonPath("$.ativo").value(false))
			.andExpect(jsonPath("$.status").value("CRITICO"));
	}

	@Test
	@DisplayName("CA-02.9 — ativo=false traz só os desativados e combina com o filtro por nome")
	void deveFiltrarPorSituacaoENome() throws Exception {
		salvar("Bomba ativa", Status.OPERACIONAL, true);
		salvar("Painel 100%", Status.OPERACIONAL, true);
		salvar("Bómba velha", Status.CRITICO, false);
		salvar("Painel velho", Status.CRITICO, false);

		mvc.perform(get(URL).param("ativo", "false"))
			.andExpect(jsonPath("$[*].nome", contains("Bómba velha", "Painel velho")));
		mvc.perform(get(URL).param("ativo", "false").param("nome", "BOM"))
			.andExpect(jsonPath("$[*].nome", contains("Bómba velha")));
		mvc.perform(get(URL).param("nome", "%")).andExpect(jsonPath("$[*].nome", contains("Painel 100%")));
		mvc.perform(get(URL).param("nome", "  "))
			.andExpect(jsonPath("$[*].nome", containsInAnyOrder("Bomba ativa", "Painel 100%")));
	}

	@Test
	@DisplayName("CA-02.14 — status filtra a lista e combina com os outros filtros")
	void deveFiltrarPorStatus() throws Exception {
		salvar("Bomba 1", Status.CRITICO, true);
		salvar("Bomba 2", Status.OPERACIONAL, true);
		salvar("Painel", Status.CRITICO, true);
		salvar("Bomba velha", Status.CRITICO, false);

		mvc.perform(get(URL).param("status", "CRITICO"))
			.andExpect(jsonPath("$[*].nome", contains("Bomba 1", "Painel")));
		mvc.perform(get(URL).param("status", "CRITICO").param("nome", "bomba").param("ativo", "false"))
			.andExpect(jsonPath("$[*].nome", contains("Bomba velha")));
		mvc.perform(get(URL).param("status", "DESATIVADO"))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.mensagem").value("Parâmetro inválido: status"));
	}

	@ParameterizedTest
	@ValueSource(strings = { "abc", "1", "yes" })
	@DisplayName("RF-01 — ativo diferente de true ou false responde 400")
	void naoDeveAceitarOutroValorDeAtivo(String ativo) throws Exception {
		mvc.perform(get(URL).param("ativo", ativo))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.mensagem").value("Parâmetro inválido: ativo"))
			.andExpect(jsonPath("$.campos").doesNotExist());
	}

	@Test
	@DisplayName("CA-02.10 — editar, alterar status ou desativar um desativado responde 422 e nada muda")
	void naoDeveAlterarDesativado() throws Exception {
		Long id = salvar("Bomba 1", Status.CRITICO, false);
		String mensagem = "Equipamento desativado não pode ser alterado";

		regraViolada(enviar(put(URL + "/" + id), edicao("Outro nome")), mensagem);
		regraViolada(enviar(patch(URL + "/" + id + "/status"), """
				{"status": "OPERACIONAL"}"""), mensagem);
		regraViolada(mvc.perform(delete(URL + "/" + id)), mensagem);
		mvc.perform(get(URL + "/" + id))
			.andExpect(jsonPath("$.nome").value("Bomba 1"))
			.andExpect(jsonPath("$.status").value("CRITICO"))
			.andExpect(jsonPath("$.ativo").value(false));
	}

	@Test
	@DisplayName("CA-02.11 — reativar responde 200 com ativo e o status de antes")
	void deveReativar() throws Exception {
		Long id = salvar("Bomba 1", Status.CRITICO, false);

		mvc.perform(patch(URL + "/" + id + "/reativar"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.ativo").value(true))
			.andExpect(jsonPath("$.status").value("CRITICO"));
	}

	@Test
	@DisplayName("CA-02.12 — reativar com nome em uso por outro ativo responde 409")
	void naoDeveReativarComNomeEmUso() throws Exception {
		Long id = salvar("Bomba 1", Status.CRITICO, false);
		salvar("bomba 1", Status.OPERACIONAL, true);

		conflito(mvc.perform(patch(URL + "/" + id + "/reativar")));
	}

	@Test
	@DisplayName("CA-02.13 — reativar equipamento já ativo responde 422")
	void naoDeveReativarEquipamentoAtivo() throws Exception {
		Long id = salvar("Bomba 1", Status.OPERACIONAL, true);

		regraViolada(mvc.perform(patch(URL + "/" + id + "/reativar")), "O equipamento já está ativo");
	}

	private Long salvar(String nome, Status status, boolean ativo) {
		Equipamento equipamento = new Equipamento(nome, Tipo.BOMBA, LocalDate.of(2024, 3, 15), status);
		if (!ativo) {
			equipamento.desativar();
		}
		return repository.save(equipamento).getId();
	}

	private String edicao(String nome) {
		return """
				{"nome": "%s", "tipo": "BOMBA", "dataInstalacao": "2024-03-15"}""".formatted(nome);
	}

	private ResultActions enviar(MockHttpServletRequestBuilder requisicao, String json) throws Exception {
		return mvc.perform(requisicao.contentType(MediaType.APPLICATION_JSON).content(json));
	}

	private void naoEncontrado(ResultActions resposta) throws Exception {
		erro(resposta, 404, "Não encontrado", "Equipamento não encontrado");
	}

	private void conflito(ResultActions resposta) throws Exception {
		erro(resposta, 409, "Conflito", NOME_EM_USO);
	}

	private void regraViolada(ResultActions resposta, String mensagem) throws Exception {
		erro(resposta, 422, "Regra de negócio violada", mensagem);
	}

	private void erro(ResultActions resposta, int codigo, String erro, String mensagem) throws Exception {
		resposta.andExpect(status().is(codigo))
			.andExpect(jsonPath("$.status").value(codigo))
			.andExpect(jsonPath("$.erro").value(erro))
			.andExpect(jsonPath("$.mensagem").value(mensagem))
			.andExpect(jsonPath("$.campos").doesNotExist());
	}

}
