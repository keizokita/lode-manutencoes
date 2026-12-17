package br.com.lode.manutencoes.equipamento.repository;

import br.com.lode.manutencoes.equipamento.domain.Equipamento;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EquipamentoRepository extends JpaRepository<Equipamento, Long> {

	boolean existsByNomeNormalizadoAndAtivoTrue(String nomeNormalizado);

}
