package br.com.lode.manutencoes.equipamento.dto;

import br.com.lode.manutencoes.equipamento.domain.Status;
import jakarta.validation.constraints.NotNull;

/** Entrada do RF-05. */
public record AlteracaoStatusRequest(@NotNull(message = "O status é obrigatório") Status status) {
}
