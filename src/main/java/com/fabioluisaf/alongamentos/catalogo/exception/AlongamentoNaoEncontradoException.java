package com.fabioluisaf.alongamentos.catalogo.exception;

import com.fabioluisaf.starter.erro.NegocioException;
import org.springframework.http.HttpStatus;

public class AlongamentoNaoEncontradoException extends NegocioException {

  public AlongamentoNaoEncontradoException() {
    super(HttpStatus.NOT_FOUND, "ALONGAMENTO_NAO_ENCONTRADO");
  }
}
