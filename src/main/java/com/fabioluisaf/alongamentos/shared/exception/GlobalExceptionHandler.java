package com.fabioluisaf.alongamentos.shared.exception;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.ServletWebRequest;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import com.fabioluisaf.alongamentos.shared.dto.ApiResponse;
import com.fabioluisaf.alongamentos.shared.dto.ErroResponse;
import com.fabioluisaf.alongamentos.shared.dto.ErroValidacao;
import com.fabioluisaf.alongamentos.shared.presentation.ApiResponsePresenter;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestControllerAdvice
@RequiredArgsConstructor
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

	private static final String ERRO_DE_VALIDACAO = "ERRO_DE_VALIDACAO";

	private final ApiResponsePresenter presenter;

	@ExceptionHandler(Exception.class)
	public ResponseEntity<ApiResponse<ErroResponse>> tratarErroInesperado(
		Exception excecao, HttpServletRequest request
	) {
		log.error("Erro inesperado ao processar requisição", excecao);
		final var status = HttpStatus.INTERNAL_SERVER_ERROR;

		return ResponseEntity.status(status)
				.body(presenter.apresentarErro(status, "ERRO_INTERNO_DO_SERVIDOR", request.getRequestURI()));
	}

	@Override
	protected ResponseEntity<Object> handleMethodArgumentNotValid(
		MethodArgumentNotValidException excecao, HttpHeaders headers,
		HttpStatusCode status, WebRequest request
	) {
		final var erros = excecao.getBindingResult().getAllErrors().stream()
				.map(erro -> new ErroValidacao(
						erro instanceof FieldError campo ? campo.getField() : null,
						traduzirCodigoValidacao(erro.getCode())
				))
				.toList();
		final var resposta = presenter.apresentarErro(status, ERRO_DE_VALIDACAO, obterCaminho(request), erros);

		return super.handleExceptionInternal(excecao, resposta, headers, status, request);
	}

	@Override
	protected ResponseEntity<Object> handleExceptionInternal(
		Exception excecao, Object body, HttpHeaders headers,
		HttpStatusCode status, WebRequest request
	) {
		final String mensagem;

		if (status.is5xxServerError()) {
			log.error("Erro ao processar requisição", excecao);
			mensagem = "ERRO_INTERNO_DO_SERVIDOR";
		} else {
			mensagem = switch (status.value()) {
				case 400 -> "REQUISICAO_INVALIDA";
				case 404 -> "RECURSO_NAO_ENCONTRADO";
				case 405 -> "METODO_HTTP_NAO_PERMITIDO";
				case 406 -> "FORMATO_DE_RESPOSTA_NAO_ACEITO";
				case 415 -> "TIPO_DE_CONTEUDO_NAO_SUPORTADO";
				default -> "NAO_FOI_POSSIVEL_PROCESSAR_A_REQUISICAO";
			};
		}

		return super.handleExceptionInternal(
				excecao, presenter.apresentarErro(status, mensagem, obterCaminho(request)), headers, status, request
		);
	}

	private static String traduzirCodigoValidacao(String codigo) {
		if (codigo == null) {
			return ERRO_DE_VALIDACAO;
		}

		return switch (codigo) {
			case "NotBlank" -> "CAMPO_NAO_PODE_FICAR_VAZIO";
			case "NotNull" -> "CAMPO_OBRIGATORIO";
			case "Positive" -> "DEVE_SER_POSITIVO";
			case "Max" -> "ACIMA_DO_MAXIMO";
			case "Size" -> "TAMANHO_INVALIDO";
			default -> ERRO_DE_VALIDACAO;
		};
	}

	private static String obterCaminho(WebRequest request) {
		return ((ServletWebRequest) request).getRequest().getRequestURI();
	}
}
