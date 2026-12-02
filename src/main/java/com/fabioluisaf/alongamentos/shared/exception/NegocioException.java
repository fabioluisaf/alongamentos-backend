package com.fabioluisaf.alongamentos.shared.exception;

import org.springframework.http.HttpStatus;

import lombok.Getter;

@Getter
public abstract class NegocioException extends RuntimeException {

	private final HttpStatus status;

	protected NegocioException(HttpStatus status, String codigo) {
		super(codigo);
		this.status = status;
	}
}
