package br.com.lode.manutencoes.equipamento.repository;

import java.util.List;

import br.com.lode.manutencoes.equipamento.domain.Equipamento;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EquipamentoRepository extends JpaRepository<Equipamento, Long> {

	/** "Containing" já escapa os caracteres % e _ do termo; termo vazio traz todos (ADR-0010). */
	List<Equipamento> findByAtivoAndNomeNormalizadoContainingOrderByNomeNormalizadoAscIdAsc(boolean ativo,
			String termoNormalizado);

	boolean existsByNomeNormalizadoAndAtivoTrue(String nomeNormalizado);

	boolean existsByNomeNormalizadoAndAtivoTrueAndIdNot(String nomeNormalizado, Long id);

}
