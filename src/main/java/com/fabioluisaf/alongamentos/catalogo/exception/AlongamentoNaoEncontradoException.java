package com.fabioluisaf.alongamentos.catalogo.exception;

import org.springframework.http.HttpStatus;

import com.fabioluisaf.starter.erro.NegocioException;

public class AlongamentoNaoEncontradoException extends NegocioException {

	public AlongamentoNaoEncontradoException() {
		super(HttpStatus.NOT_FOUND, "ALONGAMENTO_NAO_ENCONTRADO");
	}
}
