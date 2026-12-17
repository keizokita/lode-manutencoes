package br.com.lode.manutencoes.equipamento.dto;

import java.time.LocalDate;

import br.com.lode.manutencoes.equipamento.domain.Tipo;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.OptBoolean;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;

/** Entrada do RF-04. Não tem {@code status}: se vier na requisição, é ignorado (RN-08). */
public record EquipamentoEdicaoRequest(
		@NotBlank(message = "O nome é obrigatório") @Size(max = 100,
				message = "O nome deve ter no máximo 100 caracteres") String nome,
		@NotNull(message = "O tipo é obrigatório") Tipo tipo,
		@NotNull(message = "A data de instalação é obrigatória") @PastOrPresent(
				message = "A data de instalação não pode estar no futuro") @JsonFormat(pattern = "uuuu-MM-dd",
						lenient = OptBoolean.FALSE) LocalDate dataInstalacao) {

	/** Remove os espaços das pontas antes de validar o tamanho (RN-02). */
	public EquipamentoEdicaoRequest {
		nome = nome == null ? null : nome.strip();
	}

}
