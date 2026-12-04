package com.fabioluisaf.alongamentos.rotinas.exception;

import org.springframework.http.HttpStatus;

import com.fabioluisaf.alongamentos.shared.exception.NegocioException;

public class CapaNaoEncontradaException extends NegocioException {

	public CapaNaoEncontradaException() {
		super(HttpStatus.NOT_FOUND, "CAPA_NAO_ENCONTRADA");
	}
}
