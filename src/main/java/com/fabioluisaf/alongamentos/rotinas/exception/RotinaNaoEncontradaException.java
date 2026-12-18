package com.fabioluisaf.alongamentos.rotinas.exception;

import org.springframework.http.HttpStatus;

import com.fabioluisaf.starter.erro.NegocioException;

public class RotinaNaoEncontradaException extends NegocioException {

	public RotinaNaoEncontradaException() {
		super(HttpStatus.NOT_FOUND, "ROTINA_NAO_ENCONTRADA");
	}
}
