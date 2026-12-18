package com.fabioluisaf.alongamentos.catalogo.exception;

import com.fabioluisaf.starter.erro.NegocioException;
import org.springframework.http.HttpStatus;

public class AlongamentoInexistenteException extends NegocioException {

  public AlongamentoInexistenteException() {
    super(HttpStatus.BAD_REQUEST, "ALONGAMENTO_INEXISTENTE");
  }
}
