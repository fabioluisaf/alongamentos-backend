package com.fabioluisaf.alongamentos.catalogo.exception;

import org.springframework.http.HttpStatus;

import com.fabioluisaf.alongamentos.shared.exception.NegocioException;

public class AlongamentoInexistenteException extends NegocioException {

	public AlongamentoInexistenteException() {
		super(HttpStatus.BAD_REQUEST, "ALONGAMENTO_INEXISTENTE");
	}
}
