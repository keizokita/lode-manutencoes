package br.com.lode.manutencoes.equipamento.service;

import java.util.EnumSet;
import java.util.List;
import java.util.Set;

import br.com.lode.manutencoes.equipamento.domain.Equipamento;
import br.com.lode.manutencoes.equipamento.domain.NomeNormalizador;
import br.com.lode.manutencoes.equipamento.domain.Status;
import br.com.lode.manutencoes.equipamento.dto.EquipamentoCadastroRequest;
import br.com.lode.manutencoes.equipamento.dto.EquipamentoEdicaoRequest;
import br.com.lode.manutencoes.equipamento.dto.EquipamentoResponse;
import br.com.lode.manutencoes.equipamento.exception.EquipamentoNaoEncontradoException;
import br.com.lode.manutencoes.equipamento.exception.NomeEmUsoException;
import br.com.lode.manutencoes.equipamento.repository.EquipamentoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Orquestra as operações e verifica a unicidade do nome (ADR-0003, ADR-0005). */
@Service
public class EquipamentoService {

	private final EquipamentoRepository repository;

	public EquipamentoService(EquipamentoRepository repository) {
		this.repository = repository;
	}

	/** Sem status, traz todos (D-066). */
	@Transactional(readOnly = true)
	public List<EquipamentoResponse> listar(boolean ativo, String nome, Status status) {
		Set<Status> statusAceitos = status == null ? EnumSet.allOf(Status.class) : EnumSet.of(status);
		return repository
			.findByAtivoAndNomeNormalizadoContainingAndStatusInOrderByNomeNormalizadoAscIdAsc(ativo,
					NomeNormalizador.normalizar(nome), statusAceitos)
			.stream()
			.map(EquipamentoResponse::de)
			.toList();
	}

	@Transactional(readOnly = true)
	public EquipamentoResponse buscarPorId(Long id) {
		return EquipamentoResponse.de(buscar(id));
	}

	@Transactional
	public EquipamentoResponse cadastrar(EquipamentoCadastroRequest request) {
		Equipamento equipamento = new Equipamento(request.nome(), request.tipo(), request.dataInstalacao(),
				request.status());
		if (repository.existsByNomeNormalizadoAndAtivoTrue(equipamento.getNomeNormalizado())) {
			throw new NomeEmUsoException();
		}
		return EquipamentoResponse.de(repository.save(equipamento));
	}

	/** Num desativado, a entidade recusa a edição (RN-09) antes de qualquer conflito de nome. */
	@Transactional
	public EquipamentoResponse editar(Long id, EquipamentoEdicaoRequest request) {
		Equipamento equipamento = buscar(id);
		if (equipamento.isAtivo() && repository.existsByNomeNormalizadoAndAtivoTrueAndIdNot(
				NomeNormalizador.normalizar(request.nome()), id)) {
			throw new NomeEmUsoException();
		}
		equipamento.editar(request.nome(), request.tipo(), request.dataInstalacao());
		return EquipamentoResponse.de(repository.save(equipamento));
	}

	@Transactional
	public EquipamentoResponse alterarStatus(Long id, Status novoStatus) {
		Equipamento equipamento = buscar(id);
		equipamento.alterarStatus(novoStatus);
		return EquipamentoResponse.de(repository.save(equipamento));
	}

	@Transactional
	public void desativar(Long id) {
		Equipamento equipamento = buscar(id);
		equipamento.desativar();
		repository.save(equipamento);
	}

	/** Num ativo, a entidade recusa a reativação (RN-11) e a checagem de nome não se aplica. */
	@Transactional
	public EquipamentoResponse reativar(Long id) {
		Equipamento equipamento = buscar(id);
		if (!equipamento.isAtivo()
				&& repository.existsByNomeNormalizadoAndAtivoTrue(equipamento.getNomeNormalizado())) {
			throw new NomeEmUsoException();
		}
		equipamento.reativar();
		return EquipamentoResponse.de(repository.save(equipamento));
	}

	private Equipamento buscar(Long id) {
		return repository.findById(id).orElseThrow(EquipamentoNaoEncontradoException::new);
	}

}
