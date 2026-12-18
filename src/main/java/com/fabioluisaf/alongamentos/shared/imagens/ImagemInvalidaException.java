package com.fabioluisaf.alongamentos.shared.imagens;

import org.springframework.http.HttpStatus;

import com.fabioluisaf.starter.erro.NegocioException;

public class ImagemInvalidaException extends NegocioException {

	public ImagemInvalidaException(String codigo) {
		super(HttpStatus.BAD_REQUEST, codigo);
	}
}
