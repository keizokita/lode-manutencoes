package br.com.lode.manutencoes.equipamento.dto;

import java.time.LocalDate;

import br.com.lode.manutencoes.equipamento.domain.Equipamento;
import br.com.lode.manutencoes.equipamento.domain.Status;
import br.com.lode.manutencoes.equipamento.domain.Tipo;

public record EquipamentoResponse(Long id, String nome, Tipo tipo, LocalDate dataInstalacao, Status status,
		boolean ativo) {

	public static EquipamentoResponse de(Equipamento equipamento) {
		return new EquipamentoResponse(equipamento.getId(), equipamento.getNome(), equipamento.getTipo(),
				equipamento.getDataInstalacao(), equipamento.getStatus(), equipamento.isAtivo());
	}

}
