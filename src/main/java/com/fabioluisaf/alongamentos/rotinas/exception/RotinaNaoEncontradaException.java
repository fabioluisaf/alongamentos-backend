package com.fabioluisaf.alongamentos.rotinas.exception;

import org.springframework.http.HttpStatus;

import com.fabioluisaf.alongamentos.shared.exception.NegocioException;

public class RotinaNaoEncontradaException extends NegocioException {

	public RotinaNaoEncontradaException() {
		super(HttpStatus.NOT_FOUND, "ROTINA_NAO_ENCONTRADA");
	}
}
