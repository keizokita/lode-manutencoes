package br.com.lode.manutencoes.shared.error;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import br.com.lode.manutencoes.equipamento.exception.DadoInvalidoException;
import br.com.lode.manutencoes.equipamento.exception.EquipamentoNaoEncontradoException;
import br.com.lode.manutencoes.equipamento.exception.NomeEmUsoException;
import br.com.lode.manutencoes.equipamento.exception.RegraNegocioException;
import br.com.lode.manutencoes.shared.error.ErroResponse.CampoInvalido;
import org.hibernate.exception.ConstraintViolationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import tools.jackson.databind.exc.InvalidFormatException;

/** Converte toda exceção no formato de erro da SPEC-02 (ADR-0008). */
@RestControllerAdvice
public class TratadorGlobalDeErros {

	private static final Logger log = LoggerFactory.getLogger(TratadorGlobalDeErros.class);

	private static final String INDICE_NOME_ATIVO = "uk_equipamento_nome_ativo";

	@ExceptionHandler
	ResponseEntity<ErroResponse> validacao(MethodArgumentNotValidException e) {
		return camposInvalidos(e.getBindingResult()
			.getFieldErrors()
			.stream()
			.map(erro -> new CampoInvalido(erro.getField(), erro.getDefaultMessage()))
			.toList());
	}

	@ExceptionHandler
	ResponseEntity<ErroResponse> dadoInvalido(DadoInvalidoException e) {
		return camposInvalidos(List.of(new CampoInvalido(e.getCampo(), e.getMessage())));
	}

	@ExceptionHandler
	ResponseEntity<ErroResponse> corpoInvalido(HttpMessageNotReadableException e) {
		if (e.getCause() instanceof InvalidFormatException formato && !formato.getPath().isEmpty()) {
			String campo = formato.getPath().getLast().getPropertyName();
			if (formato.getTargetType().isEnum()) {
				return camposInvalidos(List.of(new CampoInvalido(campo, valoresAceitos(formato.getTargetType()))));
			}
			if (formato.getTargetType() == LocalDate.class) {
				return camposInvalidos(List
					.of(new CampoInvalido(campo, "Data de instalação inválida. Use o formato AAAA-MM-DD")));
			}
		}
		return dadosInvalidos("Corpo da requisição inválido");
	}

	@ExceptionHandler
	ResponseEntity<ErroResponse> parametroInvalido(MethodArgumentTypeMismatchException e) {
		return dadosInvalidos("Parâmetro inválido: " + e.getName());
	}

	@ExceptionHandler
	ResponseEntity<ErroResponse> parametroForaDaLista(HandlerMethodValidationException e) {
		String parametro = e.getParameterValidationResults().getFirst().getMethodParameter().getParameterName();
		return dadosInvalidos("Parâmetro inválido: " + parametro);
	}

	@ExceptionHandler
	ResponseEntity<ErroResponse> naoEncontrado(EquipamentoNaoEncontradoException e) {
		return erro(HttpStatus.NOT_FOUND, "Não encontrado", e.getMessage(), List.of());
	}

	@ExceptionHandler
	ResponseEntity<ErroResponse> nomeEmUso(NomeEmUsoException e) {
		return erro(HttpStatus.CONFLICT, "Conflito", e.getMessage(), List.of());
	}

	/** Duas requisições simultâneas passam pela checagem do service, mas o índice único barra a segunda (ADR-0005). */
	@ExceptionHandler
	ResponseEntity<ErroResponse> violacaoNoBanco(DataIntegrityViolationException e) {
		if (e.getCause() instanceof ConstraintViolationException violacao
				&& INDICE_NOME_ATIVO.equals(violacao.getConstraintName())) {
			return erro(HttpStatus.CONFLICT, "Conflito", NomeEmUsoException.MENSAGEM, List.of());
		}
		return erroInterno(e);
	}

	@ExceptionHandler
	ResponseEntity<ErroResponse> regraDeNegocio(RegraNegocioException e) {
		return erro(HttpStatus.UNPROCESSABLE_CONTENT, "Regra de negócio violada", e.getMessage(), List.of());
	}

	/** Erros HTTP do próprio Spring (rota inexistente, 405, 415) mantêm o código deles; o resto é 500. */
	@ExceptionHandler
	ResponseEntity<ErroResponse> outros(Exception e) throws Exception {
		if (e instanceof ErrorResponse) {
			throw e;
		}
		return erroInterno(e);
	}

	private ResponseEntity<ErroResponse> erroInterno(Exception e) {
		log.error("Erro não tratado", e);
		return erro(HttpStatus.INTERNAL_SERVER_ERROR, "Erro interno", "Ocorreu um erro inesperado", List.of());
	}

	private ResponseEntity<ErroResponse> camposInvalidos(List<CampoInvalido> campos) {
		return erro(HttpStatus.BAD_REQUEST, "Dados inválidos", "Um ou mais campos estão inválidos", campos);
	}

	private ResponseEntity<ErroResponse> dadosInvalidos(String mensagem) {
		return erro(HttpStatus.BAD_REQUEST, "Dados inválidos", mensagem, List.of());
	}

	private ResponseEntity<ErroResponse> erro(HttpStatus status, String erro, String mensagem,
			List<CampoInvalido> campos) {
		return ResponseEntity.status(status).body(new ErroResponse(status.value(), erro, mensagem, campos));
	}

	/** Ex.: "Tipo inválido. Valores aceitos: BOMBA, PAINEL, TUBULACAO" (CA-01.3). */
	private String valoresAceitos(Class<?> lista) {
		String valores = Arrays.stream(lista.getEnumConstants()).map(Object::toString).collect(Collectors.joining(", "));
		return lista.getSimpleName() + " inválido. Valores aceitos: " + valores;
	}

}
