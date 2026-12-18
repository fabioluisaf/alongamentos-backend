package com.fabioluisaf.alongamentos.rotinas.exception;

import com.fabioluisaf.starter.erro.NegocioException;
import org.springframework.http.HttpStatus;

public class CapaNaoEncontradaException extends NegocioException {

  public CapaNaoEncontradaException() {
    super(HttpStatus.NOT_FOUND, "CAPA_NAO_ENCONTRADA");
  }
}
