package br.com.lode.manutencoes.equipamento.domain;

import java.time.LocalDate;

import br.com.lode.manutencoes.equipamento.exception.DadoInvalidoException;
import br.com.lode.manutencoes.equipamento.exception.RegraNegocioException;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

/** Única entidade do sistema. As regras da SPEC-01 ficam aqui (ADR-0004). */
@Entity
public class Equipamento {

	private static final int TAMANHO_MAXIMO_NOME = 100;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	private String nome;

	private String nomeNormalizado;

	@Enumerated(EnumType.STRING)
	private Tipo tipo;

	private LocalDate dataInstalacao;

	@Enumerated(EnumType.STRING)
	private Status status;

	private boolean ativo;

	/** Exigido pelo JPA. */
	protected Equipamento() {
	}

	/** Sem status informado, assume Operacional (RN-06). */
	public Equipamento(String nome, Tipo tipo, LocalDate dataInstalacao, Status status) {
		definirDados(nome, tipo, dataInstalacao);
		this.status = status == null ? Status.OPERACIONAL : status;
		this.ativo = true;
	}

	/** Nunca muda o status (RN-08). */
	public void editar(String nome, Tipo tipo, LocalDate dataInstalacao) {
		recusarSeDesativado();
		definirDados(nome, tipo, dataInstalacao);
	}

	public void alterarStatus(Status novoStatus) {
		recusarSeDesativado();
		if (novoStatus == null) {
			throw new DadoInvalidoException("status", "O status é obrigatório");
		}
		if (novoStatus == status) {
			throw new RegraNegocioException("O equipamento já está com este status");
		}
		this.status = novoStatus;
	}

	/** Exclusão lógica: o registro e o status continuam como estavam (RN-09). */
	public void desativar() {
		recusarSeDesativado();
		this.ativo = false;
	}

	/** A checagem de nome repetido fica no service, porque depende do banco (RN-11). */
	public void reativar() {
		if (ativo) {
			throw new RegraNegocioException("O equipamento já está ativo");
		}
		this.ativo = true;
	}

	private void recusarSeDesativado() {
		if (!ativo) {
			throw new RegraNegocioException("Equipamento desativado não pode ser alterado");
		}
	}

	private void definirDados(String nome, Tipo tipo, LocalDate dataInstalacao) {
		if (nome == null || nome.isBlank()) {
			throw new DadoInvalidoException("nome", "O nome é obrigatório");
		}
		String nomeSemEspacos = nome.strip();
		if (nomeSemEspacos.length() > TAMANHO_MAXIMO_NOME) {
			throw new DadoInvalidoException("nome", "O nome deve ter no máximo 100 caracteres");
		}
		if (tipo == null) {
			throw new DadoInvalidoException("tipo", "O tipo é obrigatório");
		}
		if (dataInstalacao == null) {
			throw new DadoInvalidoException("dataInstalacao", "A data de instalação é obrigatória");
		}
		if (dataInstalacao.isAfter(LocalDate.now())) {
			throw new DadoInvalidoException("dataInstalacao", "A data de instalação não pode estar no futuro");
		}
		this.nome = nomeSemEspacos;
		this.nomeNormalizado = NomeNormalizador.normalizar(nomeSemEspacos);
		this.tipo = tipo;
		this.dataInstalacao = dataInstalacao;
	}

	public Long getId() {
		return id;
	}

	public String getNome() {
		return nome;
	}

	public String getNomeNormalizado() {
		return nomeNormalizado;
	}

	public Tipo getTipo() {
		return tipo;
	}

	public LocalDate getDataInstalacao() {
		return dataInstalacao;
	}

	public Status getStatus() {
		return status;
	}

	public boolean isAtivo() {
		return ativo;
	}

}
