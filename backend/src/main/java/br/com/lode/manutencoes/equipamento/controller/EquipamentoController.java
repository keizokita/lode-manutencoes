package br.com.lode.manutencoes.equipamento.controller;

import java.util.List;

import br.com.lode.manutencoes.equipamento.domain.Status;
import br.com.lode.manutencoes.equipamento.dto.AlteracaoStatusRequest;
import br.com.lode.manutencoes.equipamento.dto.EquipamentoCadastroRequest;
import br.com.lode.manutencoes.equipamento.dto.EquipamentoEdicaoRequest;
import br.com.lode.manutencoes.equipamento.dto.EquipamentoResponse;
import br.com.lode.manutencoes.equipamento.service.EquipamentoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Pattern;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/equipamentos")
@Tag(name = "Equipamentos", description = "Operações da SPEC-02")
public class EquipamentoController {

	private final EquipamentoService service;

	public EquipamentoController(EquipamentoService service) {
		this.service = service;
	}

	/** {@code ativo} é texto porque a conversão do Spring para boolean aceitaria também "1", "yes" e "on". */
	@GetMapping
	@Operation(summary = "RF-01 — Listar equipamentos",
			description = "Só os ativos por padrão; `ativo=false` lista só os desativados. Erros: 400.")
	public List<EquipamentoResponse> listar(
			@RequestParam(defaultValue = "true") @Pattern(regexp = "true|false") String ativo,
			@RequestParam(defaultValue = "") String nome, @RequestParam(required = false) Status status) {
		return service.listar(Boolean.parseBoolean(ativo), nome, status);
	}

	@GetMapping("/{id}")
	@Operation(summary = "RF-02 — Buscar equipamento por id",
			description = "Devolve o equipamento ativo ou desativado. Erros: 404.")
	public EquipamentoResponse buscarPorId(@PathVariable Long id) {
		return service.buscarPorId(id);
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	@Operation(summary = "RF-03 — Cadastrar equipamento", description = "Erros: 400 e 409.")
	public EquipamentoResponse cadastrar(@Valid @RequestBody EquipamentoCadastroRequest request) {
		return service.cadastrar(request);
	}

	@PutMapping("/{id}")
	@Operation(summary = "RF-04 — Editar equipamento",
			description = "Muda nome, tipo e data; nunca o status. Erros: 400, 404, 409 e 422.")
	public EquipamentoResponse editar(@PathVariable Long id, @Valid @RequestBody EquipamentoEdicaoRequest request) {
		return service.editar(id, request);
	}

	@PatchMapping("/{id}/status")
	@Operation(summary = "RF-05 — Alterar status",
			description = "O novo status deve ser diferente do atual. Erros: 400, 404 e 422.")
	public EquipamentoResponse alterarStatus(@PathVariable Long id,
			@Valid @RequestBody AlteracaoStatusRequest request) {
		return service.alterarStatus(id, request.status());
	}

	@DeleteMapping("/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	@Operation(summary = "RF-06 — Desativar equipamento",
			description = "Não apaga o registro: marca como desativado. Erros: 404 e 422.")
	public void desativar(@PathVariable Long id) {
		service.desativar(id);
	}

	@PatchMapping("/{id}/reativar")
	@Operation(summary = "RF-17 — Reativar equipamento",
			description = "Devolve o status de antes da desativação. Erros: 404, 409 e 422.")
	public EquipamentoResponse reativar(@PathVariable Long id) {
		return service.reativar(id);
	}

}
