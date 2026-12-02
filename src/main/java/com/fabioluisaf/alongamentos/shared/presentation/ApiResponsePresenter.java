package com.fabioluisaf.alongamentos.shared.presentation;

import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import com.fabioluisaf.alongamentos.shared.config.ApiProperties;
import com.fabioluisaf.alongamentos.shared.dto.ApiResponse;
import com.fabioluisaf.alongamentos.shared.dto.ErroResponse;
import com.fabioluisaf.alongamentos.shared.dto.ErroValidacao;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class ApiResponsePresenter {

	private final ApiProperties apiProperties;
	private final Clock relogio;

	public <T> ApiResponse<T> apresentar(T dados) {
		return new ApiResponse<>(dados, apiProperties.versao());
	}

	public <T> ResponseEntity<ApiResponse<T>> apresentarCriado(UUID id, T dados) {
		final var localizacao = ServletUriComponentsBuilder.fromCurrentRequestUri()
				.path("/{id}")
				.buildAndExpand(id)
				.toUri();

		return ResponseEntity.created(localizacao).body(apresentar(dados));
	}

	public ApiResponse<ErroResponse> apresentarErro(HttpStatusCode status, String codigo, String caminho) {
		return apresentarErro(status, codigo, caminho, List.of());
	}

	public ApiResponse<ErroResponse> apresentarErro(
			HttpStatusCode status, String codigo, String caminho, List<ErroValidacao> errosValidacao
	) {
		return apresentar(new ErroResponse(status.value(), codigo, caminho, Instant.now(relogio), errosValidacao));
	}
}
