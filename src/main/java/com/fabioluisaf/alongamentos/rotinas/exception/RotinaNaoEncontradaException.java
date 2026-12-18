package com.fabioluisaf.alongamentos.rotinas.exception;

import com.fabioluisaf.starter.erro.NegocioException;
import org.springframework.http.HttpStatus;

public class RotinaNaoEncontradaException extends NegocioException {

  public RotinaNaoEncontradaException() {
    super(HttpStatus.NOT_FOUND, "ROTINA_NAO_ENCONTRADA");
  }
}
